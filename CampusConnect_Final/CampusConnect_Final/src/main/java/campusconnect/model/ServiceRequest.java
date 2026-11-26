package campusconnect.model;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
public abstract class ServiceRequest implements Prioritizable {
    private static final AtomicInteger NEXT = new AtomicInteger(1);
    private final int ticketNumber;
    private final Student student;
    private final String concern;
    private int priority;
    private RequestStatus status;
    protected ServiceRequest(Student student, int priority, String concern) {
        this(NEXT.getAndIncrement(), student, priority, concern, RequestStatus.PENDING);
    }
    protected ServiceRequest(int number, Student student, int priority, String concern, RequestStatus status) {
        if (number < 1) throw new IllegalArgumentException("Ticket number must be positive.");
        if(student==null)throw new IllegalArgumentException("Student is required.");
        this.student=student;
        this.concern=Student.requireText(concern,"Concern");
        this.status=Objects.requireNonNull(status); setPriority(priority); ticketNumber=number;
        NEXT.accumulateAndGet(number+1, Math::max);
    }
    public static boolean isValidPriority(int priority) { return priority>=1 && priority<=5; }
    public final void setPriority(int priority) {
        if (!isValidPriority(priority)) throw new IllegalArgumentException("Priority must be 1-5.");
        this.priority=priority;
    }
    public final int getPriority(){return priority;}
    public final Student getStudent(){return student;}
    public final String getConcern(){return concern;}
    public final int getTicketNumber(){return ticketNumber;}
    public final String getTicketId(){return String.format(java.util.Locale.ROOT,"CC-%03d",ticketNumber);}
    public final RequestStatus getStatus(){return status;}
    public final ServiceCategory category(){return ServiceCategory.valueOf(getCategory());}
    protected final int applyPriority(int baseDays){return priority==5?Math.max(1,baseDays-1):baseDays;}
    public abstract int estimateDays();
    public abstract String getCategory();
    public final ServiceRequest copy(){return create(category(),ticketNumber,student,priority,concern,status);}
    public final ServiceRequest withStatus(RequestStatus next){return create(category(),ticketNumber,student,priority,concern,next);}
    public static ServiceRequest create(ServiceCategory c,int id,Student s,int p,String concern,RequestStatus status){
        return switch(Objects.requireNonNull(c)) {
            case ENROLLMENT -> new EnrollmentRequest(id,s,p,concern,status);
            case DOCUMENT -> new DocumentRequest(id,s,p,concern,status);
            case PAYMENT -> new PaymentConcern(id,s,p,concern,status);
            case ADVISING -> new AdvisingRequest(id,s,p,concern,status);
        };
    }
}
