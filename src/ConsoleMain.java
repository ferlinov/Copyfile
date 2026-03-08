import core.CopyEngine;
import core.model.BackupConfig;
import error.FileErrorHandler;
import error.ErrorHandle;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;

public class ConsoleMain {
    private static CopyEngine copyEngine = new CopyEngine();
    private static FileErrorHandler errorLogger = FileErrorHandler.getInstance();
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("               FILE COPY PROGRAM");
        System.out.println("============================================================");
        
        errorLogger.logInfo("Program started");
        
        while (true) {
            printMainMenu();
            int choice = getUserChoice(1, 5);
            
            switch (choice) {
                case 1:
                    copyFileMenu();
                    break;
                case 2:
                    viewAllLogs();
                    break;
                case 3:
                    viewLogsBySeverity();
                    break;
                case 4:
                    clearAllLogs();
                    break;
                case 5:
                    System.out.println("\nProgram terminated. Goodbye!");
                    errorLogger.logInfo("Program terminated");
                    errorLogger.closeConnection();
                    return;
            }
        }
    }
    
    private static void printMainMenu() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("MAIN MENU");
        System.out.println("=".repeat(60));
        System.out.println("1. [Copy] Copy file");
        System.out.println("2. [Logs] View all logs");
        System.out.println("3. [Filter] View logs by type");
        System.out.println("4. [Clear] Clear all logs");
        System.out.println("5. [Exit] Exit");
        System.out.print("\n>> Choose menu item (1-5): ");
    }
    
    private static int getUserChoice(int min, int max) {
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            if (choice < min || choice > max) {
                System.out.print("! Invalid input. Please choose " + min + "-" + max + ": ");
                return getUserChoice(min, max);
            }
            return choice;
        } catch (NumberFormatException e) {
            System.out.print("! Invalid input. Please enter a number: ");
            return getUserChoice(min, max);
        }
    }
    
    private static void copyFileMenu() {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("FILE COPY");
        System.out.println("-".repeat(60));
        
        System.out.print("Enter source file path: ");
        String sourcePath = scanner.nextLine().trim().replace("\"", "");
        
        System.out.print("Enter target file path: ");
        String targetPath = scanner.nextLine().trim().replace("\"", "");
        
        Path source = Paths.get(sourcePath);
        
        if (!Files.exists(source)) {
            System.out.println("\n! ERROR: Source file does not exist!");
            System.out.println("  Path: " + source.toAbsolutePath());
            errorLogger.logWarning("Attempt to copy non-existent file: " + sourcePath);
            
            System.out.print("\nPress Enter to continue...");
            scanner.nextLine();
            return;
        }
        
        if (Files.isDirectory(source)) {
            System.out.println("\n! ERROR: Path points to a directory, but file is required!");
            errorLogger.logWarning("Attempt to copy directory: " + sourcePath);
            
            System.out.print("\nPress Enter to continue...");
            scanner.nextLine();
            return;
        }
        
        System.out.print("\nDelete source file after copying? (y/n): ");
        boolean deleteSource = scanner.nextLine().trim().toLowerCase().startsWith("y");
        
        System.out.print("Overwrite source file? (y/n): ");
        boolean overwriteSource = scanner.nextLine().trim().toLowerCase().startsWith("y");
        
        BackupConfig config = new BackupConfig(sourcePath, targetPath, deleteSource, overwriteSource);
        
        System.out.println("\n" + "-".repeat(60));
        System.out.println("COPY STARTED:");
        System.out.println("  Source: " + sourcePath);
        System.out.println("  Target: " + targetPath);
        System.out.println("  Delete source: " + (deleteSource ? "Yes" : "No"));
        System.out.println("  Overwrite: " + (overwriteSource ? "Yes" : "No"));
        System.out.println("-".repeat(60));
        
        boolean result = copyEngine.startCopy(config);
        
        System.out.println("-".repeat(60));
        if (result) {
            System.out.println("COPY COMPLETED SUCCESSFULLY!");
        } else {
            System.out.println("ERROR DURING COPYING!");
        }
        System.out.println("-".repeat(60));
        
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
    
    private static void viewAllLogs() {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("ALL LOGS");
        System.out.println("-".repeat(60));
        
        List<ErrorHandle> logs = errorLogger.getAllErrors();
        
        if (logs.isEmpty()) {
            System.out.println("No logs available.");
        } else {
            System.out.println("Total records: " + logs.size());
            System.out.println();
            
            for (int i = 0; i < logs.size(); i++) {
                ErrorHandle log = logs.get(i);
                String severity = log.getSeverity();
                String prefix = switch (severity) {
                    case "ERROR" -> "[ERROR]";
                    case "WARNING" -> "[WARN] ";
                    case "INFO" -> "[INFO] ";
                    default -> "[LOG]  ";
                };
                
                String timestamp = log.getTimestep().toString().replace("T", " ").substring(0, 19);
                System.out.printf("%d. %s %s - %s%n", i + 1, prefix, timestamp, log.getTextMessage());
            }
        }
        
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
    
    private static void viewLogsBySeverity() {
        System.out.println("\n" + "-".repeat(60));
        System.out.println("SELECT LOG TYPE");
        System.out.println("-".repeat(60));
        System.out.println("1. ERROR (errors)");
        System.out.println("2. WARNING (warnings)");
        System.out.println("3. INFO (information)");
        System.out.print(">> Your choice (1-3): ");
        
        int choice = getUserChoice(1, 3);
        String severity = switch (choice) {
            case 1 -> "ERROR";
            case 2 -> "WARNING";
            case 3 -> "INFO";
            default -> "INFO";
        };
        
        List<ErrorHandle> logs = errorLogger.getErrorsByseverty(severity);
        
        System.out.println("\n" + "-".repeat(60));
        System.out.println("LOGS TYPE: " + severity);
        System.out.println("-".repeat(60));
        
        if (logs.isEmpty()) {
            System.out.println("No logs of type " + severity + " available.");
        } else {
            System.out.println("Records found: " + logs.size());
            System.out.println();
            
            for (int i = 0; i < logs.size(); i++) {
                ErrorHandle log = logs.get(i);
                String timestamp = log.getTimestep().toString().replace("T", " ").substring(0, 19);
                System.out.printf("%d. [%s] %s%n", i + 1, timestamp, log.getTextMessage());
            }
        }
        
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
    
    private static void clearAllLogs() {
        System.out.print("\nAre you sure you want to clear all logs? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        
        if (confirm.startsWith("y")) {
            errorLogger.clearAllLogs();
            System.out.println("Logs cleared successfully!");
        } else {
            System.out.println("Operation cancelled.");
        }
        
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
}