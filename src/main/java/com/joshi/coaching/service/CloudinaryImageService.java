package com.joshi.coaching.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CloudinaryImageService {
    private final String cloudName, apiKey, apiSecret;
    public CloudinaryImageService(@Value("${cloudinary.cloud-name:}") String cloudName, @Value("${cloudinary.api-key:}") String apiKey, @Value("${cloudinary.api-secret:}") String apiSecret) {
        this.cloudName=cloudName; this.apiKey=apiKey; this.apiSecret=apiSecret;
    }
    public Map<String,Object> uploadDocument(MultipartFile file,String folder) {
        validate(file,8L*1024*1024); String type=file.getContentType()==null?"":file.getContentType().toLowerCase(Locale.ROOT);
        boolean image=type.equals("image/jpeg")||type.equals("image/png")||type.equals("image/webp");
        boolean document=type.equals("application/pdf")||type.equals("text/plain")||type.equals("application/msword")||type.equals("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        if(!image&&!document) throw new IllegalArgumentException("Allowed attachments: JPG, PNG, WEBP, PDF, DOC or DOCX.");
        String safeFolder=(folder==null?"learning-resources":folder).replaceAll("[^a-zA-Z0-9_/-]","");
        return upload(file,"joshi-online-coaching/"+safeFolder,image?"image":"raw");
    }
    private void validate(MultipartFile file,long max){
        if(file==null||file.isEmpty())throw new IllegalArgumentException("Please select a file.");
        if(file.getSize()>max)throw new IllegalArgumentException("File is too large. Maximum allowed size is 8 MB.");
        String name=file.getOriginalFilename()==null?"":file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if(name.endsWith(".jsp")||name.endsWith(".html")||name.endsWith(".htm")||name.endsWith(".js")||name.endsWith(".exe")||name.endsWith(".bat")||name.endsWith(".sh"))throw new IllegalArgumentException("This file type is not allowed.");
    }
    @SuppressWarnings("unchecked") private Map<String,Object> upload(MultipartFile file,String folder,String resourceType){
        if(cloudName.isBlank()||apiKey.isBlank()||apiSecret.isBlank())throw new IllegalStateException("Cloudinary is not configured. Set CLOUDINARY_CLOUD_NAME, CLOUDINARY_API_KEY and CLOUDINARY_API_SECRET.");
        try{Cloudinary cloudinary=new Cloudinary(ObjectUtils.asMap("cloud_name",cloudName,"api_key",apiKey,"api_secret",apiSecret,"secure",true));return (Map<String,Object>)cloudinary.uploader().upload(file.getBytes(),ObjectUtils.asMap("folder",folder,"resource_type",resourceType,"use_filename",true,"unique_filename",true));}
        catch(IOException ex){throw new IllegalStateException("Unable to upload file. Please try again.",ex);}
    }
}
