package campusconnect.test;
import campusconnect.model.*;
import campusconnect.service.*;
import campusconnect.exception.*;
import java.util.*;
public final class ServiceTest {
    private static int passed;
    @FunctionalInterface interface Test {void run()throws Exception;}
    static void test(String name,Test t)throws Exception{t.run();passed++;System.out.println("PASS | "+name);}
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    static ServiceRequest request(int n,ServiceCategory c,int p){return ServiceRequest.create(c,n,new Student("S"+(n%2),"Student "+n),p,"Concern "+n,RequestStatus.PENDING);}
    static RequestService fixture()throws Exception{RequestService s=new RequestService();s.add(request(1,ServiceCategory.DOCUMENT,5));s.add(request(2,ServiceCategory.ENROLLMENT,3));s.add(request(3,ServiceCategory.PAYMENT,5));return s;}
    public static void main(String[]args)throws Exception{
        test("T01 category estimates and priority boundaries",()->{int[] days={3,2,1,4};for(var c:ServiceCategory.values()){check(request(1,c,1).estimateDays()==days[c.ordinal()]);check(request(1,c,5).estimateDays()==Math.max(1,days[c.ordinal()]-1));}try{request(1,ServiceCategory.PAYMENT,0);throw new AssertionError();}catch(IllegalArgumentException expected){check(!expected.getMessage().isEmpty());}});
        test("T02 duplicate ID leaves map queue set unchanged",()->{var s=fixture();var before=s.pendingIds();var r=Result.attempt(()->s.add(request(1,ServiceCategory.ADVISING,1)));check(r.error() instanceof DuplicateTicketException);check(s.summary().total()==3&&before.equals(s.pendingIds()));s.assertConsistent();System.out.println("  input CC-001 -> "+r.error().getMessage()+"; retained="+s.summary().total());});
        test("T03 invalid PENDING to COMPLETED recovers",()->{var s=fixture();try{s.updateStatus("CC-001",RequestStatus.COMPLETED);throw new AssertionError();}catch(InvalidRequestException e){System.out.println("  "+e.getMessage());}check(s.find("CC-001").orElseThrow().getStatus()==RequestStatus.PENDING);s.assertConsistent();});
        test("T04 empty queue returns Optional.empty",()->check(new RequestService().processNext().isEmpty()));
        test("T05 missing ticket and student searches",()->{var s=fixture();check(s.find("missing").isEmpty()&&s.searchStudent("missing").isEmpty());});
        test("T06 priority estimate ID sorting ties",()->{var s=fixture();s.add(request(4,ServiceCategory.DOCUMENT,5));check(s.listAll().stream().map(ServiceRequest::getTicketId).toList().equals(List.of("CC-001","CC-003","CC-004","CC-002")));});
        test("T07 counts and average verified",()->{var s=fixture();var r=s.summary();check(r.total()==3&&r.uniqueStudents()==2&&r.byStatus().get(RequestStatus.PENDING)==3&&r.byCategory().get(ServiceCategory.DOCUMENT)==1&&Math.abs(r.averageDays()-5.0/3)<1e-9);System.out.println("  "+r);});
        test("T08 FIFO processes arrival not sorted priority",()->{var s=fixture();s.processNext();check(s.processNext().orElseThrow().getTicketId().equals("CC-002"));s.assertConsistent();});
        test("T09 deletion synchronizes queue and unique students",()->{var s=fixture();s.remove("CC-002");check(s.studentIds().equals(Set.of("S1"))&&!s.pendingIds().contains("CC-002"));s.assertConsistent();});
        test("T10 defensive list and entity copies",()->{var s=fixture();s.listAll().get(0).setPriority(1);check(s.find("CC-001").orElseThrow().getPriority()==5);try{s.listAll().clear();throw new AssertionError();}catch(UnsupportedOperationException expected){check(s.summary().total()==3);}});
        test("T11 category status filter and student search",()->{var s=fixture();check(s.filter(ServiceCategory.DOCUMENT,RequestStatus.PENDING).size()==1&&s.searchStudent("S1").size()==2);});
        test("T12 terminal status cannot reopen",()->{var s=fixture();s.updateStatus("CC-001",RequestStatus.IN_PROGRESS);s.updateStatus("CC-001",RequestStatus.COMPLETED);check(!Result.attempt(()->s.updateStatus("CC-001",RequestStatus.PENDING)).succeeded());s.assertConsistent();});
        test("T13 restore preserves queue order and status",()->{var s=fixture();s.processNext();var restored=RequestService.restore(s.insertionOrder());check(restored.pendingIds().equals(s.pendingIds()));restored.assertConsistent();});
        test("T14 TSA2 compatibility no fixed batch limit",()->{var m=new RequestManager(1);m.add(request(1,ServiceCategory.PAYMENT,2));m.add(request(2,ServiceCategory.ADVISING,2));check(m.size()==2&&m.highestPriority().getTicketNumber()==1&&m.countCategory("PAYMENT")==1);});
        test("T15 exception wrapping retains original cause",()->{var cause=new NumberFormatException("abc");check(new InvalidRequestException("Use a whole number",cause).getCause()==cause);});
        test("T16 missing remove and null status keep state",()->{var s=fixture();check(!Result.attempt(()->s.remove("unknown")).succeeded());check(!Result.attempt(()->s.updateStatus("CC-001",null)).succeeded());check(s.summary().total()==3);s.assertConsistent();});
        System.out.println("TOTAL: "+passed+" passed, 0 failed");
    }
}
