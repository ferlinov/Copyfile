package error;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import error.ErrorHandle;

public class FileErrorHandler {
    private static FileErrorHandler instance;
    private final List<ErrorHandle> errors;

    private FileErrorHandler(){
        this.errors = new ArrayList<>();
        logInfo("Logging system initialized");
    }

    public static synchronized FileErrorHandler getInstance(){
        if(instance == null){
            instance = new FileErrorHandler();
        }
        return instance;
    }

    public void logError(String message, Exception e){
        ErrorHandle error = ErrorHandle.createFileError(message, e);
        errors.add(error);
        System.out.println("[ERROR] " + message);
    }

    public void logWarning(String message){
        ErrorHandle error = ErrorHandle.createFileWarning(message);
        errors.add(error);
        System.out.println("[WARNING] " + message);
    }

    public void logInfo(String message){
        ErrorHandle error = ErrorHandle.createFileInfo(message);
        errors.add(error);
        System.out.println("[INFO] " + message);
    }
    
    public List<ErrorHandle> getErrorsByseverty(String severity){
        List<ErrorHandle> result = new ArrayList<>();
        for (ErrorHandle error : errors) {
            if (error.getSeverity().equals(severity)) {
                result.add(error);
            }
        }
        return result;
    }

    public List<ErrorHandle> getAllErrors(){
        return new ArrayList<>(errors); 
    }

    public void clearAllLogs() {
        errors.clear();
        System.out.println("All logs cleared");
    }
    
    public void closeConnection() {
        System.out.println("Logging finished");
    }
}