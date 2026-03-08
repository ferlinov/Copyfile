package core.model;

import java.nio.file.Path;
import java.nio.file.Paths;

public class BackupConfig {
    private final Path sourcePath;
    private final Path targetPath;
    private final boolean deleteSource;
    private final boolean overwriteSource;
    
    public BackupConfig(String sourcePath, String targetPath){
        this.sourcePath = Paths.get(sourcePath);
        this.targetPath = Paths.get(targetPath);
        this.deleteSource = false;
        this.overwriteSource = true;
    }

    public BackupConfig(String sourcePath, String targetPath, boolean deleteSource, boolean overwriteSource){
        this.sourcePath = Paths.get(sourcePath);
        this.targetPath = Paths.get(targetPath);
        this.deleteSource = deleteSource;
        this.overwriteSource = overwriteSource;
    }

    public Path getsourcePath(){
        return sourcePath;
    }

    public Path gettargetPath(){
        return targetPath;
    }

    public boolean getdeleteSource(){
        return deleteSource;
    }

    public boolean getoverwriteSource(){
        return overwriteSource;
    }

    public void validate() throws IllegalArgumentException{
        if(sourcePath == null || sourcePath.toString().trim().isEmpty()){
            throw new IllegalArgumentException("Source path cannot be empty");
        }
        if(targetPath == null || targetPath.toString().trim().isEmpty()){
            throw new IllegalArgumentException("Target path cannot be empty");
        }
        if(sourcePath.equals(targetPath)){
            throw new IllegalArgumentException("Source and target cannot be the same");
        }
    }
}