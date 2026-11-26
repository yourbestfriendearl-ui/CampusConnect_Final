package campusconnect.service;

import campusconnect.model.*;
import campusconnect.exception.InvalidRequestException;
/** TSA2 compatibility facade: capacity is now an initial sizing hint, not a batch limit. */
public final class RequestManager {
    private final RequestService service=new RequestService();
    public RequestManager(int capacity){if(capacity<1)throw new IllegalArgumentException("Capacity must be positive.");}
    public void add(ServiceRequest r){try{service.add(r);}catch(InvalidRequestException e){throw new IllegalArgumentException(e.getMessage(),e);}}
    public int size(){return service.summary().total();}
    public ServiceRequest get(int i){return service.insertionOrder().get(i);}
    public int countCategory(String c){return Math.toIntExact(service.summary().byCategory().get(ServiceCategory.valueOf(c)));}
    public ServiceRequest highestPriority(){return service.insertionOrder().stream().max(java.util.Comparator.comparingInt(ServiceRequest::getPriority)).orElseThrow(()->new IllegalStateException("No requests yet."));}
    public double averageDays(){return service.summary().averageDays();}
}
