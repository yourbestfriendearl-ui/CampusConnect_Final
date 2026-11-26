package campusconnect.exception;

public final class DuplicateTicketException extends InvalidRequestException {
    private static final long serialVersionUID=1L;
    public DuplicateTicketException(String id){super("Ticket "+id+" already exists. Choose another number.");}
}
