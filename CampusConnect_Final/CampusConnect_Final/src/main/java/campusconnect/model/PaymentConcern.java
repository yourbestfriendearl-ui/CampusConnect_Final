package campusconnect.model;

public final class PaymentConcern extends ServiceRequest {
    public PaymentConcern(Student s,int p,String concern) {super(s,p,concern);}
    public PaymentConcern(int id,Student s,int p,String concern,RequestStatus status) {super(id,s,p,concern,status);}
    @Override public int estimateDays() {return applyPriority(1);}
    @Override public String getCategory() {return "PAYMENT";}
}
