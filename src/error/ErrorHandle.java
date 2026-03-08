package error;
import java.time.LocalDateTime;

public class ErrorHandle {
    private final LocalDateTime timestep;
    private final String text_message;
    private final String stackTrace;
    private final String severty;
    
    public ErrorHandle(LocalDateTime timestep, String text_message, String stackTrace, String severty){
        this.timestep = timestep;
        this.text_message = text_message;
        this.stackTrace = stackTrace;
        this.severty = severty;
    }

    public static ErrorHandle createFileError(String message, Exception e){
        return new ErrorHandle(
            LocalDateTime.now(),
            message,
            getStackTraceAsString(e),
            "ERROR"
        );
    }

    public static ErrorHandle createFileWarning(String message){
        return new ErrorHandle(
            LocalDateTime.now(), 
            message, 
            null, 
            "WARNING");
    }

    public static ErrorHandle createFileInfo(String message){
        return new ErrorHandle(
        LocalDateTime.now(),
         message, 
         null, 
         "INFO");
    }

    private static String getStackTraceAsString(Exception e){
        StringBuilder stroka = new StringBuilder();
        for(StackTraceElement val : e.getStackTrace()){
            stroka.append(val.toString()).append("\n");
        }
        return stroka.toString();
    }

    public LocalDateTime getTimestep(){
        return timestep;
    }

    public String getTextMessage(){
        return text_message;
    }

    public String getStackTrace(){
        return stackTrace;
    }

    public String getSeverity(){
        return severty;
    }
}