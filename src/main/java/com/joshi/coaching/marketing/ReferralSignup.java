package com.joshi.coaching.marketing;
import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
@Document(collection="coaching_referral_signups")
public class ReferralSignup {
 @Id private String id;
 @Indexed private String referrerUserId;
 @Indexed(unique=true) private String referredUserId;
 private String referralCode;
 private String status="REGISTERED";
 private Instant createdAt=Instant.now();
 public String getId(){return id;} public void setId(String v){id=v;}
 public String getReferrerUserId(){return referrerUserId;} public void setReferrerUserId(String v){referrerUserId=v;}
 public String getReferredUserId(){return referredUserId;} public void setReferredUserId(String v){referredUserId=v;}
 public String getReferralCode(){return referralCode;} public void setReferralCode(String v){referralCode=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
}
