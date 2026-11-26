package campusconnect.model;

public final class EnrollmentRequest extends ServiceRequest {
    public EnrollmentRequest(Student s,int p,String concern) {super(s,p,concern);}
    public EnrollmentRequest(int id,Student s,int p,String concern,RequestStatus status) {super(id,s,p,concern,status);}
    @Override public int estimateDays() {return applyPriority(3);}
    @Override public String getCategory() {return "ENROLLMENT";}
}
