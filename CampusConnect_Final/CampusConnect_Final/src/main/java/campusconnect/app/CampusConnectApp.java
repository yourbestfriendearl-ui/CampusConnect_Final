package campusconnect.app;

import campusconnect.model.*;
import campusconnect.service.*;
import campusconnect.exception.*;
import java.util.*;
public final class CampusConnectApp {
    private CampusConnectApp(){}
    public static ServiceRequest createRequest(String category,Student s,int p,String concern){
        return switch(ServiceCategory.valueOf(Objects.requireNonNull(category).strip().toUpperCase(Locale.ROOT))){
            case DOCUMENT -> new DocumentRequest(s,p,concern);case ENROLLMENT -> new EnrollmentRequest(s,p,concern);
            case PAYMENT -> new PaymentConcern(s,p,concern);case ADVISING -> new AdvisingRequest(s,p,concern);
        };
    }
    public static void main(String[] args) throws InvalidRequestException {
        RequestService service=new RequestService();
        if(args.length>0 && args[0].equals("--demo")){demo(service);return;}
        System.out.println("CampusConnect | add, list, find, student, filter, status, remove, next, report, quit");
        try(Scanner in=new Scanner(System.in)){
            while(true){
                String action=read(in,"Action: ");if(action==null||action.equals("quit"))break;
                try{
                    switch(action){
                        case "add" -> {int id=Integer.parseInt(required(in,"Ticket number: "));String sid=required(in,"Student ID: ");String name=required(in,"Student name: ");ServiceCategory cat=ServiceCategory.valueOf(required(in,"Category ENROLLMENT/DOCUMENT/PAYMENT/ADVISING: ").toUpperCase(Locale.ROOT));int priority=Integer.parseInt(required(in,"Priority 1-5: "));String concern=required(in,"Concern: ");service.add(ServiceRequest.create(cat,id,new Student(sid,name),priority,concern,RequestStatus.PENDING));System.out.println("Ticket added.");}
                        case "list" -> print(service.listAll());
                        case "find" -> print(service.find(required(in,"Ticket ID (CC-001): ")).stream().toList());
                        case "student" -> print(service.searchStudent(required(in,"Student ID: ")));
                        case "filter" -> print(service.filter(ServiceCategory.valueOf(required(in,"Category: ").toUpperCase(Locale.ROOT)),RequestStatus.valueOf(required(in,"Status: ").toUpperCase(Locale.ROOT))));
                        case "status" -> {service.updateStatus(required(in,"Ticket ID: "),RequestStatus.valueOf(required(in,"New status: ").toUpperCase(Locale.ROOT)));System.out.println("Status updated.");}
                        case "remove" -> {service.remove(required(in,"Ticket ID: "));System.out.println("Ticket removed.");}
                        case "next" -> System.out.println(service.processNext().map(ServiceRequest::getTicketId).orElse("Queue is empty."));
                        case "report" -> System.out.println(service.summary());
                        default -> System.out.println("Choose a listed action.");
                    }
                }catch(InvalidRequestException|IllegalArgumentException ex){System.out.println("Please correct the request: "+ex.getMessage());}
                service.assertConsistent();
            }
        }
    }
    private static String read(Scanner in,String label){System.out.print(label);return in.hasNextLine()?in.nextLine().strip():null;}
    private static String required(Scanner in,String label){String v=read(in,label);if(v==null)throw new IllegalArgumentException("Input ended. Enter quit to leave.");return v;}
    private static void print(List<ServiceRequest> list){if(list.isEmpty())System.out.println("No matching tickets.");for(var r:list)System.out.printf("%s | %s | %s | %d | %d days | %s%n",r.getTicketId(),r.getStudent().getName(),r.getCategory(),r.getPriority(),r.estimateDays(),r.getStatus());}
    private static void demo(RequestService s)throws InvalidRequestException{
        s.add(new DocumentRequest(1,new Student("S1","Earl Christian Velasquez"),5,"Transcript",RequestStatus.PENDING));
        s.add(new EnrollmentRequest(2,new Student("S2","John Joseph Cuaresma"),3,"Enrollment check",RequestStatus.PENDING));
        s.add(new AdvisingRequest(3,new Student("S3","Patrick Andrei Agosto"),2,"Course advising",RequestStatus.PENDING));
        Result<ServiceRequest> duplicate=Result.attempt(()->s.add(s.find("CC-001").orElseThrow()));
        System.out.println("Duplicate recovery: "+duplicate.error().getMessage());s.assertConsistent();
        print(s.listAll());System.out.println(s.summary());System.out.println("Process next: "+s.processNext().orElseThrow().getTicketId());s.assertConsistent();
    }
}
