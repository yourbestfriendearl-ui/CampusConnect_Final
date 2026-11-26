package campusconnect.test;
import campusconnect.model.*;
import campusconnect.service.RequestManager;
import campusconnect.app.CampusConnectApp;
public class RegressionTest {
    static int passed;
    static final Student STUDENT = new Student("2026-001", "Ana Cruz");
    static void check(String name, Object expected, Object actual) {
        if (!expected.equals(actual)) throw new AssertionError(name + ": expected " + expected + ", actual " + actual);
        passed++;
        System.out.println("PASS | " + name + " | expected=" + expected + " | actual=" + actual);
    }
    static void rejects(String name, Runnable action) {
        boolean rejected = false;
        try { action.run(); } catch (IllegalArgumentException | IllegalStateException e) { rejected = true; }
        check(name, true, rejected);
    }
    static ServiceRequest request(String category, int priority) {
        return CampusConnectApp.createRequest(category, STUDENT, priority, "Test concern");
    }
    public static void main(String[] args) {
        check("T1 normal payment", 1, request("PAYMENT", 3).estimateDays());
        check("T2 lower boundary", 1, request("DOCUMENT", 1).getPriority());
        rejects("T3 invalid upper input", () -> request("DOCUMENT", 6));
        check("T4 advising priority rule", 3, request("ADVISING", 5).estimateDays());
        RequestManager manager = new RequestManager(5);
        ServiceRequest e1=request("ENROLLMENT",3), d=request("DOCUMENT",5),
            p=request("PAYMENT",1), a=request("ADVISING",4), e2=request("ENROLLMENT",5);
        manager.add(e1); manager.add(d); manager.add(p); manager.add(a); manager.add(e2);
        check("T5 summary including first tied request", true,
            manager.size()==5 && manager.countCategory("ENROLLMENT")==2
            && manager.countCategory("DOCUMENT")==1 && manager.countCategory("PAYMENT")==1
            && manager.countCategory("ADVISING")==1 && manager.highestPriority().getTicketNumber()==d.getTicketNumber()
            && Math.abs(manager.averageDays()-2.2)<0.0001);
        ServiceRequest[] mixed = {request("DOCUMENT",3),request("PAYMENT",3),request("ADVISING",3),request("ENROLLMENT",3)};
        String estimates="";
        for (ServiceRequest r:mixed) estimates+=r.estimateDays()+" ";
        check("P1 common reference runtime dispatch", "2 1 4 3 ", estimates);
        estimates="";
        for (ServiceRequest r:mixed) { Prioritizable capability=r; capability.setPriority(5); estimates+=r.estimateDays()+" "; }
        check("P2 interface update then runtime dispatch", "1 1 3 2 ", estimates);
        String[] categories={"ENROLLMENT","DOCUMENT","PAYMENT","ADVISING"};
        int[] bases={3,2,1,4};
        for(int c=0;c<4;c++) for(int priority=1;priority<=5;priority++)
            check("Rule matrix "+categories[c]+" priority "+priority,
                priority==5?Math.max(1,bases[c]-1):bases[c], request(categories[c],priority).estimateDays());
        rejects("Blank ID",()->new Student(" ","Ana"));
        rejects("Null name",()->new Student("1",null));
        rejects("Null student",()->new DocumentRequest(null,1,"Concern"));
        rejects("Blank concern",()->new DocumentRequest(STUDENT,1," "));
        rejects("Priority zero",()->request("DOCUMENT",0));
        rejects("Invalid setter",()->d.setPriority(6));
        check("Failed setter preserves state",5,d.getPriority());
        rejects("Unknown category",()->request("OTHER",3));
        manager.add(request("PAYMENT",2)); check("Dynamic manager accepts sixth request",6,manager.size());
        rejects("Null request",()->new RequestManager(1).add(null));
        RequestManager empty=new RequestManager(2);
        check("Empty average",0.0,empty.averageDays());
        rejects("Empty highest",()->empty.highestPriority());
        empty.add(d); rejects("Duplicate request",()->empty.add(d));
        ServiceRequest first=request("PAYMENT",1), second=request("PAYMENT",1);
        check("Static ticket sequence", first.getTicketNumber()+1, second.getTicketNumber());
        System.out.println("TOTAL: "+passed+" checks passed; 0 failed.");
    }
}
