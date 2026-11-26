package campusconnect.dao;

import desktop.dao.JdbcStore;
import campusconnect.model.*;
import campusconnect.service.RequestService;
import java.sql.*;
import java.util.*;
public final class RequestDao extends JdbcStore<RequestService>{
    public RequestDao(){super("campusconnect");}
    public RequestDao(String url){super(url,true);}
    @Override protected RequestService load(Connection c)throws Exception{
        List<ServiceRequest> records=new ArrayList<>();
        try(PreparedStatement p=c.prepareStatement("SELECT * FROM tickets ORDER BY arrival_order");ResultSet r=p.executeQuery()){
            while(r.next())records.add(ServiceRequest.create(ServiceCategory.valueOf(r.getString("category")),r.getInt("ticket_number"),new Student(r.getString("student_id"),r.getString("student_name")),r.getInt("priority"),r.getString("concern"),RequestStatus.valueOf(r.getString("status"))));
        }
        return RequestService.restore(records);
    }
    @Override protected void save(Connection c,RequestService s)throws SQLException{
        s.assertConsistent();clear(c,"DELETE FROM tickets");int arrival=0;
        try(PreparedStatement p=c.prepareStatement("INSERT INTO tickets(ticket_number,arrival_order,student_id,student_name,category,priority,concern,status) VALUES(?,?,?,?,?,?,?,?)")){
            for(ServiceRequest r:s.insertionOrder()){p.setInt(1,r.getTicketNumber());p.setInt(2,++arrival);p.setString(3,r.getStudent().getId());p.setString(4,r.getStudent().getName());p.setString(5,r.getCategory());p.setInt(6,r.getPriority());p.setString(7,r.getConcern());p.setString(8,r.getStatus().name());one(p);}
        }
    }
}
