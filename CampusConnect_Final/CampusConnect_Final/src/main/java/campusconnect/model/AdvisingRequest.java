package campusconnect.model;

public final class AdvisingRequest extends ServiceRequest {
    public AdvisingRequest(Student s,int p,String concern) {super(s,p,concern);}
    public AdvisingRequest(int id,Student s,int p,String concern,RequestStatus status) {super(id,s,p,concern,status);}
    @Override public int estimateDays() {return applyPriority(4);}
    @Override public String getCategory() {return "ADVISING";}
}
