package campusconnect.service;

import campusconnect.model.*;
import java.util.Map;
public record RequestSummary(Map<ServiceCategory,Long> byCategory,Map<RequestStatus,Long> byStatus,
                             double averageDays,int uniqueStudents,int total){
    public RequestSummary {var categories=new java.util.EnumMap<ServiceCategory,Long>(ServiceCategory.class);categories.putAll(byCategory);byCategory=java.util.Collections.unmodifiableMap(categories);var statuses=new java.util.EnumMap<RequestStatus,Long>(RequestStatus.class);statuses.putAll(byStatus);byStatus=java.util.Collections.unmodifiableMap(statuses);}
}
