package campusconnect.ui;

import desktop.ui.DesktopWindow;
import campusconnect.dao.RequestDao;
import campusconnect.model.*;
import campusconnect.service.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Locale;
public final class CampusWindow extends DesktopWindow{
    private static final long serialVersionUID=1L;
    private final transient RequestDao dao=new RequestDao();
    private final DefaultTableModel rows=model("Ticket","Student ID","Name","Category","Priority","Days","Status","Concern");
    private final JTable table=table(rows);
    private final JTextField ticket=new JTextField(),student=new JTextField(),name=new JTextField(),concern=new JTextField(),search=new JTextField();
    private final JSpinner priority=new JSpinner(new SpinnerNumberModel(3,1,5,1));
    private final JComboBox<ServiceCategory> category=new JComboBox<>(ServiceCategory.values());
    private final JComboBox<RequestStatus> status=new JComboBox<>(RequestStatus.values());
    private final JComboBox<String> categoryFilter=new JComboBox<>(new String[]{"All categories","ENROLLMENT","DOCUMENT","PAYMENT","ADVISING"});
    private final JComboBox<String> statusFilter=new JComboBox<>(new String[]{"All statuses","PENDING","IN_PROGRESS","COMPLETED","CANCELLED"});
    private final JTextArea report=new JTextArea(6,70);
    private transient RequestService view;
    public CampusWindow(){
        super("CampusConnect | DW21");
        JPanel heading=new JPanel(new BorderLayout());heading.add(new JLabel("CampusConnect - Student service desk"),BorderLayout.WEST);body.add(heading,BorderLayout.NORTH);
        JPanel editor=form();field(editor,"Ticket number (positive integer)",ticket);field(editor,"Student ID",student);field(editor,"Student name",name);field(editor,"Category",category);field(editor,"Priority (5 is highest)",priority);field(editor,"Concern",concern);field(editor,"New status",status);
        button(editor,"Add ticket",this::add);button(editor,"Update selected status",this::update);button(editor,"Delete selected",this::delete);button(editor,"Process next pending",()->runTask("Next pending ticket processed (or queue empty).",()->dao.change(s->s.processNext()),this::display));button(editor,"Clear fields",()->{ticket.setText("");student.setText("");name.setText("");concern.setText("");table.clearSelection();});
        JPanel left=new JPanel(new BorderLayout());left.add(editor,BorderLayout.NORTH);left.setPreferredSize(new Dimension(330,520));body.add(left,BorderLayout.WEST);
        JPanel main=new JPanel(new BorderLayout(8,8));JPanel filters=new JPanel(new GridLayout(2,3,6,6));filters.add(new JLabel("Ticket / student / name / concern"));filters.add(categoryFilter);filters.add(statusFilter);filters.add(search);button(filters,"Search / apply filters",this::filter);button(filters,"List / refresh",this::refresh);main.add(filters,BorderLayout.NORTH);main.add(new JScrollPane(table),BorderLayout.CENTER);report.setEditable(false);report.setLineWrap(true);report.setWrapStyleWord(true);main.add(new JScrollPane(report),BorderLayout.SOUTH);body.add(main,BorderLayout.CENTER);
        table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0){int i=table.convertRowIndexToModel(table.getSelectedRow());ticket.setText(rows.getValueAt(i,0).toString().substring(3));student.setText(rows.getValueAt(i,1).toString());name.setText(rows.getValueAt(i,2).toString());category.setSelectedItem(ServiceCategory.valueOf(rows.getValueAt(i,3).toString()));priority.setValue(rows.getValueAt(i,4));status.setSelectedItem(RequestStatus.valueOf(rows.getValueAt(i,6).toString()));concern.setText(rows.getValueAt(i,7).toString());}});
        runTask("Ready. Add a ticket or refresh existing records.",()->{dao.initialize();return dao.read();},this::display);
    }
    private void add(){try{int n=Integer.parseInt(ticket.getText().strip());ServiceRequest r=ServiceRequest.create((ServiceCategory)category.getSelectedItem(),n,new Student(student.getText(),name.getText()),(Integer)priority.getValue(),concern.getText(),RequestStatus.PENDING);runTask("Ticket saved.",()->dao.change(s->s.add(r)),this::display);}catch(IllegalArgumentException e){inputError(e);}}
    private String selected(){if(table.getSelectedRow()<0)throw new IllegalArgumentException("Select a ticket in the table first.");return rows.getValueAt(table.convertRowIndexToModel(table.getSelectedRow()),0).toString();}
    private void update(){try{String id=selected();RequestStatus next=(RequestStatus)status.getSelectedItem();runTask("Status saved.",()->dao.change(s->s.updateStatus(id,next)),this::display);}catch(IllegalArgumentException e){inputError(e);}}
    private void delete(){try{String id=selected();if(confirm("Permanently delete "+id+"?"))runTask("Ticket deleted.",()->dao.change(s->s.remove(id)),this::display);}catch(IllegalArgumentException e){inputError(e);}}
    private void refresh(){search.setText("");categoryFilter.setSelectedIndex(0);statusFilter.setSelectedIndex(0);runTask("Loaded committed records.",()->{dao.initialize();return dao.read();},this::display);}
    private void display(RequestService s){view=s;filter();}
    private void filter(){
        rows.setRowCount(0);if(view==null)return;String q=search.getText().strip().toLowerCase(Locale.ROOT);ServiceCategory c=categoryFilter.getSelectedIndex()==0?null:ServiceCategory.valueOf((String)categoryFilter.getSelectedItem());RequestStatus st=statusFilter.getSelectedIndex()==0?null:RequestStatus.valueOf((String)statusFilter.getSelectedItem());
        table.getRowSorter().setSortKeys(null);
        for(var r:view.filter(c,st)){String text=(r.getTicketId()+" "+r.getStudent().getId()+" "+r.getStudent().getName()+" "+r.getConcern()).toLowerCase(Locale.ROOT);if(text.contains(q))rows.addRow(new Object[]{r.getTicketId(),r.getStudent().getId(),r.getStudent().getName(),r.getCategory(),r.getPriority(),r.estimateDays(),r.getStatus(),r.getConcern()});}
        var s=view.summary();report.setText("All committed tickets: "+s.total()+" | Unique students: "+s.uniqueStudents()+String.format(Locale.ROOT," | Average estimate: %.2f days%n",s.averageDays())+"Category counts: "+s.byCategory()+"\nStatus counts: "+s.byStatus()+"\nPending FIFO: "+view.pendingIds()+"\nDefault order: priority descending, estimated days ascending, ticket ID. Click a column to change the view.");
    }
    @Override protected void clearView(){view=null;rows.setRowCount(0);report.setText("View cleared after failure. Refresh to reload committed database state.");}
    public static void main(String[]args){SwingUtilities.invokeLater(()->new CampusWindow().setVisible(true));}
}
