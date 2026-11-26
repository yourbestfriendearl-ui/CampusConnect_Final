package campusconnect.model;

public final class DocumentRequest extends ServiceRequest {
    public DocumentRequest(Student s,int p,String concern) {super(s,p,concern);}
    public DocumentRequest(int id,Student s,int p,String concern,RequestStatus status) {super(id,s,p,concern,status);}
    @Override public int estimateDays() {return applyPriority(2);}
    @Override public String getCategory() {return "DOCUMENT";}
}
