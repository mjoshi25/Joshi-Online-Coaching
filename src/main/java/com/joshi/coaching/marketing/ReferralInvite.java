package com.joshi.coaching.marketing;
import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
@Document(collection="coaching_referral_invites")
public class ReferralInvite {
 @Id private String id;
 @Indexed(unique=true) private String code;
 @Indexed private String referrerUserId;
 private Instant createdAt=Instant.now();
 public String getId(){return id;} public void setId(String v){id=v;}
 public String getCode(){return code;} public void setCode(String v){code=v;}
 public String getReferrerUserId(){return referrerUserId;} public void setReferrerUserId(String v){referrerUserId=v;}
 public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
}
