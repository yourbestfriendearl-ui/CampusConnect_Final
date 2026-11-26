package campusconnect.test;
import campusconnect.dao.RequestDao;
import campusconnect.model.*;
import campusconnect.exception.*;
import desktop.dao.PersistenceException;
import java.nio.file.*;
import java.util.concurrent.*;

/** Requires the real H2 driver. No mock SQL or substituted success output. */
public final class DatabaseTest {
    private static int passed;
    @FunctionalInterface interface Test{void run()throws Exception;}
    static void test(String label,Test t)throws Exception{t.run();passed++;System.out.println("PASS | "+label);}
    static void check(boolean v){if(!v)throw new AssertionError();}
    static RequestDao db()throws Exception{var d=new RequestDao("jdbc:h2:mem:campus"+System.nanoTime()+";DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=3000");d.initialize();return d;}
    static ServiceRequest r(int n,String concern){return new DocumentRequest(n,new Student("S"+n,"Student "+n),5,concern,RequestStatus.PENDING);}
    public static void main(String[]args)throws Exception{
        Class.forName("org.h2.Driver");
        if(args.length==2){var d=new RequestDao(args[1]);d.initialize();if(args[0].equals("--write"))d.change(s->s.add(r(1,"Persist me")));else check(d.read().find("CC-001").orElseThrow().getConcern().equals("Persist me"));return;}
        test("D01 schema initialization idempotent",()->{var d=db();d.initialize();check(d.read().summary().total()==0);});
        test("D02 insert and reload",()->{var d=db();d.change(s->s.add(r(1,"Transcript")));check(d.read().find("CC-001").isPresent());});
        test("D03 prepared SQL preserves quote injection text",()->{var d=db();String text="O'Reilly'); DROP TABLE tickets;--";d.change(s->s.add(r(1,text)));check(d.read().find("CC-001").orElseThrow().getConcern().equals(text));d.change(s->s.add(r(2,"Second")));check(d.read().summary().total()==2);});
        test("D04 duplicate rolls back",()->{var d=db();d.change(s->s.add(r(1,"Original")));try{d.change(s->s.add(r(1,"Changed")));throw new AssertionError();}catch(DuplicateTicketException expected){check(d.read().find("CC-001").orElseThrow().getConcern().equals("Original"));}});
        test("D05 invalid status transaction rollback",()->{var d=db();d.change(s->s.add(r(1,"A")));try{d.change(s->s.updateStatus("CC-001",RequestStatus.COMPLETED));throw new AssertionError();}catch(InvalidRequestException expected){check(d.read().pendingIds().size()==1);}});
        test("D06 FIFO persists arrival order",()->{var d=db();d.change(s->{s.add(r(2,"Second number first arrival"));s.add(r(1,"First number second arrival"));});d.change(s->s.processNext());check(d.read().find("CC-002").orElseThrow().getStatus()==RequestStatus.IN_PROGRESS);});
        test("D07 delete and repeated delete recovery",()->{var d=db();d.change(s->s.add(r(1,"A")));d.change(s->s.remove("CC-001"));try{d.change(s->s.remove("CC-001"));throw new AssertionError();}catch(InvalidRequestException expected){check(d.read().summary().total()==0);}});
        test("D08 callback failure rolls back earlier changes",()->{var d=db();try{d.change(s->{s.add(r(1,"A"));throw new InvalidRequestException("forced failure");});throw new AssertionError();}catch(InvalidRequestException expected){check(d.read().summary().total()==0);}});
        test("D09 SQL length failure rolls back deleted snapshot",()->{var d=db();d.change(s->s.add(r(1,"Keep")));try{d.change(s->s.add(r(2,"x".repeat(4001))));throw new AssertionError();}catch(PersistenceException expected){check(d.read().summary().total()==1&&d.read().find("CC-001").isPresent());check(expected.getCause()!=null);}});
        test("D10 outage preserves cause and normal store recovers",()->{var d=db();d.change(s->s.add(r(1,"Keep")));try{new RequestDao("jdbc:h2:tcp://127.0.0.1:1/missing").read();throw new AssertionError();}catch(PersistenceException expected){check(expected.getCause()!=null&&d.read().summary().total()==1);}});
        test("D11 interrupted transaction cannot commit",()->{var d=db();try{d.change(s->{s.add(r(1,"A"));Thread.currentThread().interrupt();});throw new AssertionError();}catch(InterruptedException expected){Thread.interrupted();check(d.read().summary().total()==0);}finally{Thread.interrupted();}});
        test("D12 concurrent clients do not lose updates",()->{String url="jdbc:h2:mem:concurrent"+System.nanoTime()+";DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=5000";var a=new RequestDao(url);var b=new RequestDao(url);a.initialize();try(ExecutorService pool=Executors.newFixedThreadPool(2)){Future<?> first=pool.submit(()->{try{a.change(s->s.add(r(1,"A")));}catch(Exception e){throw new CompletionException(e);}});Future<?> second=pool.submit(()->{try{b.change(s->s.add(r(2,"B")));}catch(Exception e){throw new CompletionException(e);}});first.get();second.get();}check(a.read().summary().total()==2);});
        test("D13 separate JVM restart persistence",()->{Path dir=Files.createTempDirectory("campus-restart-");String url="jdbc:h2:"+dir.resolve("db").toAbsolutePath();for(String mode:new String[]{"--write","--read"}){Process p=new ProcessBuilder(Path.of(System.getProperty("java.home"),"bin","java").toString(),"-cp",System.getProperty("java.class.path"),DatabaseTest.class.getName(),mode,url).inheritIO().start();check(p.waitFor()==0);}});
        System.out.println("TOTAL: "+passed+" passed, 0 failed");
    }
}
