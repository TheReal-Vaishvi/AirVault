package com.example.airvault.models;

public class FileModel {
    private String filedId;
    private String fileName;
    private String fileUrl;
    private String fileType;
    private long fileSize;
    private String userId;
    private long uploadedAt;

    //empty constructor for firestore
    public FileModel(){
    }
    
    //constructor
    public FileModel(String filedId,String fileName,String fileUrl, String fileType,long fileSize, String userId, long uploadedAt){
        this.filedId = filedId;
        this.fileName = fileName;
        this.fileUrl = fileUrl;
        this.fileType = fileType;
        this.fileSize = fileSize;
        this.userId = userId;
        this.uploadedAt = uploadedAt;
    }

    public String getFiledId() {
        return filedId;
    }

    public void setFiledId(String filedId) {
        this.filedId = filedId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public String getFileType() {
        return fileType;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public long getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(long uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}
