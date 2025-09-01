package cn.yxgeneral.weavestudio.tianyuaccount;

import javax.mail.*;
import javax.mail.internet.*;

import com.sun.mail.util.MailSSLSocketFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

public class TACMailService {
    Session MailSession;
    Properties MailProperties;
    MailSSLSocketFactory MailSSLSocketFactory;
    public static TACMailService instance;
    public TACMailService(){
        instance = this;
        init();
    }
    public static TACMailService getInstance(){
        return instance;
    }
    public void init(){
        MailProperties = System.getProperties();
        MailProperties.setProperty("mail.smtp.host", TACConfigManager.SMTPHost);
        //MailProperties.put("mail.smtp.port", TACConfigManager.SMTPPort);
        MailProperties.put("mail.smtp.auth", "true");
        MailProperties.put("mail.smtp.ssl.enable", "true");
        try{
            MailSSLSocketFactory = new MailSSLSocketFactory();
        }catch(Exception e){
            TianyuAccount.error(e.toString());
            MailSSLSocketFactory = null;
            MailSession = null;
            TianyuAccount.error("TACMailService refresh failed");
            return;
        }
        MailSSLSocketFactory.setTrustAllHosts(true);
        MailProperties.put("mail.smtp.ssl.socketFactory", MailSSLSocketFactory);
        MailSession = Session.getDefaultInstance(MailProperties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(TACConfigManager.SMTPUser, TACConfigManager.SMTPPassword);
            }
        });
        TianyuAccount.info("TACMailService refresh success");
    }
    public void sendVerifyCode(String QQ, String code, String playerName, String playerName2, boolean normal){
        if (MailSession == null){
            init();
        }
        try{
            MimeMessage message = new MimeMessage(MailSession);
            message.setFrom(new InternetAddress(
                    TACConfigManager.getConfigString("email.message.author")+ " <" + TACConfigManager.SMTPUser + ">"));
            message.addRecipient(Message.RecipientType.TO, new InternetAddress(QQ+"@qq.com"));
            message.setSubject(TACConfigManager.getConfigString("email.message.subject"));
            String template;
            if(normal){
                template = TACConfigManager.getConfigString("email.message.normal_content");
            }else{
                template = TACConfigManager.getConfigString("email.message.burner_content");
            }
            DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime expire = now.plusSeconds(TACConfigManager.VerifyCodeTimeout);
            template = template.replace("{TACVerifyService}", code)
                    .replace("{LocalTime}", now.format(format))
                    .replace("{PlayerName}", playerName)
                    .replace("{PlayerName2}", playerName2)
                    .replace("{ExpireTime}", expire.format(format))
                    .replace("\\n", "\n");
            message.setText(template);
            Transport.send(message);
        }catch (MessagingException e){
            TianyuAccount.error(e.toString());
        }
    }
}
