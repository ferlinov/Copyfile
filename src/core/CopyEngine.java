package core;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.Scanner;
import error.FileErrorHandler;
import core.model.BackupConfig;

public class CopyEngine {
    private final FileErrorHandler errorLogger;
    private boolean running = false;

    public CopyEngine() {
        this.errorLogger = FileErrorHandler.getInstance();
    }

    public boolean startCopy(BackupConfig config) {
        try {
            config.validate();
        } catch(IllegalArgumentException iae) {
            errorLogger.logError("Invalid configuration parameter:", iae);
            return false;
        }

        running = true;
        errorLogger.logInfo("Start copy from " + config.getsourcePath() + " to " + config.gettargetPath());

        try {
            if(!Files.exists(config.gettargetPath())) {
                Files.createFile(config.gettargetPath());
                errorLogger.logInfo("Target file created");
            } else {
                errorLogger.logInfo("Target file already exists");
            }

            if(!Files.isDirectory(config.getsourcePath())) {
                copyFile(config);
                if(config.getdeleteSource()) {
                    deleteSourceFile(config);
                }
                if(config.getoverwriteSource()) {
                    overwriteSource(config);
                }
            } else {
                errorLogger.logWarning("Program works only with files. You specified a directory path");
            }
            return true;
        } catch(IOException e) {
            errorLogger.logError("Error creating file", e);
            return false;
        } finally {
            running = false;
        }
    }

    private void copyFile(BackupConfig config){
        try {
            FileChannel fileChannel = FileChannel.open(config.getsourcePath(), StandardOpenOption.READ);
            ByteBuffer buffer = ByteBuffer.allocate(1024);
            int bytesRead = fileChannel.read(buffer);
            StringBuilder fileContent = new StringBuilder();
            errorLogger.logInfo("Starting file copy, stream opened");
            
            while(bytesRead != -1){
                buffer.flip();
                while(buffer.hasRemaining()){
                    fileContent.append((char) buffer.get());
                }
                buffer.clear();
                bytesRead = fileChannel.read(buffer);
            }
            fileChannel.close();
            errorLogger.logInfo("Copy to buffer completed, stream closed");
            
            try {
                FileChannel targetChannel = FileChannel.open(config.gettargetPath(), StandardOpenOption.WRITE);
                ByteBuffer writeBuffer = ByteBuffer.allocate(4096);
                String[] lines = fileContent.toString().split("\n");
                
                for(String line : lines){
                    String lineWithBreak = line + "\n";
                    if(lineWithBreak.length() > writeBuffer.capacity()){
                        errorLogger.logWarning("Line in text is larger than copy channel buffer");
                        errorLogger.logInfo("Starting byte-by-byte write");
                        for(char ch : lineWithBreak.toCharArray()){
                            writeBuffer.put((byte) ch);
                            writeBuffer.flip();
                            targetChannel.write(writeBuffer);
                            writeBuffer.clear();
                        }
                    } else {
                        writeBuffer.put(lineWithBreak.getBytes());
                        writeBuffer.flip();
                        targetChannel.write(writeBuffer);
                        writeBuffer.clear();
                    }
                }
                targetChannel.close();
            } catch(IOException e) {
                errorLogger.logError("Data transfer from buffer failed due to error: ", e);
            }
        } catch(IOException e) {
            errorLogger.logError("Failed to open stream for reading file: ", e);
        }
    }

    private void deleteSourceFile(BackupConfig config){
        try {
            Files.delete(config.getsourcePath());
            errorLogger.logInfo("Source file successfully deleted");
        } catch(IOException e) {
            errorLogger.logError("Failed to delete source file: ", e);
        }
    }

    private void overwriteSource(BackupConfig config){
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter text to overwrite the file:");
        String userInput = scanner.nextLine();
        
        try {
            FileChannel sourceChannel = FileChannel.open(config.getsourcePath(), StandardOpenOption.WRITE);
            ByteBuffer buffer = ByteBuffer.allocate(4096);
            sourceChannel.truncate(0);
            String[] linesToWrite = userInput.split("\n");
            
            for(String line : linesToWrite){
                String lineWithBreak = line + "\n";
                if(lineWithBreak.length() > buffer.capacity()){
                    errorLogger.logWarning("Line does not fit into buffer, starting substring write");
                    double substringCount = Math.ceil((double) lineWithBreak.length() / buffer.capacity());
                    int substringLength = buffer.capacity();
                    int startIndex = 0;
                    int endIndex = substringLength;
                    
                    for(int i = 0; i < substringCount; i++){
                        if(i + 1 != substringCount) {
                            buffer.put(lineWithBreak.substring(startIndex, endIndex).getBytes());
                            startIndex = endIndex;
                            endIndex = endIndex + substringLength;
                        } else {
                            buffer.put(lineWithBreak.substring(startIndex).getBytes());
                        }
                        buffer.flip();
                        sourceChannel.write(buffer);
                        buffer.clear();
                    }
                } else {
                    buffer.put(lineWithBreak.getBytes());
                    buffer.flip();
                    sourceChannel.write(buffer);
                    buffer.clear();
                }
            }
            errorLogger.logInfo("File successfully overwritten");
            sourceChannel.close();
        } catch(IOException e) {
            errorLogger.logError("Error opening stream to overwrite source file", e);
        }
    }
}