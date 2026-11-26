package campusconnect.service;

import campusconnect.model.*;
import campusconnect.exception.*;
import java.util.*;
/** The map owns all records; queue and set are rebuilt from it after each mutation. */
public final class RequestService {
    private final Map<String,ServiceRequest> tickets=new LinkedHashMap<>();
    private final Queue<ServiceRequest> pending=new ArrayDeque<>();
    private final Set<String> studentIds=new LinkedHashSet<>();
    public synchronized ServiceRequest add(ServiceRequest value) throws InvalidRequestException {
        if(value==null)throw new InvalidRequestException("A request is required.");
        if(tickets.containsKey(value.getTicketId()))throw new DuplicateTicketException(value.getTicketId());
        if(value.getStatus()!=RequestStatus.PENDING)throw new InvalidRequestException("New requests must be PENDING.");
        tickets.put(value.getTicketId(),value.copy());reindex();return value.copy();
    }
    public synchronized Optional<ServiceRequest> find(String id){
        ServiceRequest r=tickets.get(id==null?"":id.strip().toUpperCase(Locale.ROOT));
        return r==null?Optional.empty():Optional.of(r.copy());
    }
    public synchronized ServiceRequest updateStatus(String id,RequestStatus next) throws InvalidRequestException {
        ServiceRequest old=require(id);
        boolean allowed=switch(old.getStatus()){
            case PENDING -> next==RequestStatus.IN_PROGRESS || next==RequestStatus.CANCELLED;
            case IN_PROGRESS -> next==RequestStatus.COMPLETED || next==RequestStatus.CANCELLED;
            case COMPLETED,CANCELLED -> false;
        };
        if(!allowed)throw new InvalidRequestException("Cannot change "+old.getStatus()+" to "+next+". Pending work must start before completion; terminal tickets cannot reopen.");
        ServiceRequest changed=old.withStatus(next);tickets.put(old.getTicketId(),changed);reindex();return changed.copy();
    }
    public synchronized ServiceRequest remove(String id) throws InvalidRequestException {
        ServiceRequest old=require(id);tickets.remove(old.getTicketId());reindex();return old.copy();
    }
    public synchronized Optional<ServiceRequest> processNext() throws InvalidRequestException {
        ServiceRequest r=pending.peek();return r==null?Optional.empty():Optional.of(updateStatus(r.getTicketId(),RequestStatus.IN_PROGRESS));
    }
    public synchronized List<ServiceRequest> listAll(){
        return tickets.values().stream().sorted(Comparator.comparingInt(ServiceRequest::getPriority).reversed()
            .thenComparingInt(ServiceRequest::estimateDays).thenComparing(ServiceRequest::getTicketId)).map(ServiceRequest::copy).toList();
    }
    public synchronized List<ServiceRequest> insertionOrder(){return tickets.values().stream().map(ServiceRequest::copy).toList();}
    public synchronized List<ServiceRequest> searchStudent(String id){return listAll().stream().filter(r->r.getStudent().getId().equals(id==null?"":id.strip())).toList();}
    public synchronized List<ServiceRequest> filter(ServiceCategory category,RequestStatus status){
        return listAll().stream().filter(r->(category==null||r.category()==category)&&(status==null||r.getStatus()==status)).toList();
    }
    public synchronized Set<String> studentIds(){return Set.copyOf(studentIds);}
    public synchronized List<String> pendingIds(){return pending.stream().map(ServiceRequest::getTicketId).toList();}
    public synchronized RequestSummary summary(){
        Map<ServiceCategory,Long> cats=new EnumMap<>(ServiceCategory.class);for(var c:ServiceCategory.values())cats.put(c,0L);
        Map<RequestStatus,Long> states=new EnumMap<>(RequestStatus.class);for(var s:RequestStatus.values())states.put(s,0L);
        for(ServiceRequest r:tickets.values()){cats.merge(r.category(),1L,Long::sum);states.merge(r.getStatus(),1L,Long::sum);}
        return new RequestSummary(cats,states,tickets.values().stream().mapToInt(ServiceRequest::estimateDays).average().orElse(0),studentIds.size(),tickets.size());
    }
    public static RequestService restore(List<ServiceRequest> records) throws InvalidRequestException {
        RequestService result=new RequestService();
        for(ServiceRequest r:records){if(result.tickets.putIfAbsent(r.getTicketId(),r.copy())!=null)throw new DuplicateTicketException(r.getTicketId());}
        result.reindex();result.assertConsistent();return result;
    }
    public synchronized void assertConsistent(){
        List<String> expected=tickets.values().stream().filter(r->r.getStatus()==RequestStatus.PENDING).map(ServiceRequest::getTicketId).toList();
        Set<String> ids=new HashSet<>();for(ServiceRequest r:tickets.values())ids.add(r.getStudent().getId());
        if(!expected.equals(pendingIds())||!ids.equals(studentIds))throw new IllegalStateException("Ticket indexes diverged.");
    }
    private ServiceRequest require(String id)throws InvalidRequestException{return find(id).orElseThrow(()->new InvalidRequestException("Ticket not found: "+id+". Refresh and select an existing ticket."));}
    private void reindex(){pending.clear();studentIds.clear();for(ServiceRequest r:tickets.values()){if(r.getStatus()==RequestStatus.PENDING)pending.add(r);studentIds.add(r.getStudent().getId());}}
}
