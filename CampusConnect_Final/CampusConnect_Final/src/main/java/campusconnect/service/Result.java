package campusconnect.service;

import campusconnect.exception.InvalidRequestException;
import java.util.Optional;
public record Result<T>(T value, InvalidRequestException error) {
    @FunctionalInterface public interface Operation<T>{T run() throws InvalidRequestException;}
    public static <T> Result<T> attempt(Operation<T> op){
        try{return new Result<>(op.run(),null);}catch(InvalidRequestException ex){return new Result<>(null,ex);}
    }
    public boolean succeeded(){return error==null;}
    public Optional<T> optional(){return Optional.ofNullable(value);}
}
