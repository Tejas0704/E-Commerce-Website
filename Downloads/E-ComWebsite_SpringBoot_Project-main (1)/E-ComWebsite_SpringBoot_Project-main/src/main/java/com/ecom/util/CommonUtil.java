package com.ecom.util;

import java.io.UnsupportedEncodingException;
import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl; // ADDED THIS IMPORT
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import com.ecom.model.ProductOrder;
import com.ecom.model.UserDtls;
import com.ecom.service.UserService;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class CommonUtil {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private UserService userService;

    public Boolean sendMail(String url, String reciepentEmail) throws UnsupportedEncodingException, MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);

        helper.setFrom("dhabe.swapnil@gmail.com", "Shopping Cart");
        helper.setTo(reciepentEmail);

        String content = "<p>Hello,</p>" + "<p>You have requested to reset your password.</p>"
                + "<p>Click the link below to change your password:</p>" + "<p><a href=\"" + url
                + "\">Change my password</a></p>";
        helper.setSubject("Password Reset");
        helper.setText(content, true);
        mailSender.send(message);
        return true;
    }

    public static String generateUrl(HttpServletRequest request) {
        String siteUrl = request.getRequestURL().toString();
        return siteUrl.replace(request.getServletPath(), "");
    }

    public Boolean sendMailForProductOrder(ProductOrder order, String status) throws Exception {

        // *** DEBUGGING BLOCK: FORCE CREDENTIALS ***
        // This ignores application.properties and uses what you type here.
        JavaMailSenderImpl gmailSender = (JavaMailSenderImpl) mailSender;
        gmailSender.setUsername("dhabe.swapnil@gmail.com");
        
        // !!! PASTE YOUR APP PASSWORD BELOW INSIDE THE QUOTES !!!
        gmailSender.setPassword("PASTE_YOUR_APP_PASSWORD_HERE"); 
        
        // *******************************************

        String msg = "<p>Hello [[name]],</p>"
                + "<p>Thank you order <b>[[orderStatus]]</b>.</p>"
                + "<p><b>Product Details:</b></p>"
                + "<p>Name : [[productName]]</p>"
                + "<p>Category : [[category]]</p>"
                + "<p>Quantity : [[quantity]]</p>"
                + "<p>Price : [[price]]</p>"
                + "<p>Payment Type : [[paymentType]]</p>";

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message);

        helper.setFrom("dhabe.swapnil@gmail.com", "Shopping Cart");

        if (order.getOrderAddress() != null) {
            helper.setTo(order.getOrderAddress().getEmail());
            msg = msg.replace("[[name]]", safe(order.getOrderAddress().getFirstName()));
        } else {
            helper.setTo(order.getUser().getEmail());
            msg = msg.replace("[[name]]", "Customer");
        }

        msg = msg.replace("[[orderStatus]]", safe(status));
        
        if (order.getProduct() != null) {
            msg = msg.replace("[[productName]]", safe(order.getProduct().getTitle()));
            msg = msg.replace("[[category]]", safe(order.getProduct().getCategory()));
        } else {
            msg = msg.replace("[[productName]]", "N/A");
            msg = msg.replace("[[category]]", "N/A");
        }

        msg = msg.replace("[[quantity]]", safe(order.getQuantity()));
        msg = msg.replace("[[price]]", safe(order.getPrice()));
        msg = msg.replace("[[paymentType]]", safe(order.getPaymentType()));

        helper.setSubject("Product Order Status");
        helper.setText(msg, true);
        mailSender.send(message);
        return true;
    }

    public UserDtls getLoggedInUserDetails(Principal p) {
        String email = p.getName();
        UserDtls userDtls = userService.getUserByEmail(email);
        return userDtls;
    }

    private String safe(Object value) {
        if (value == null) {
            return ""; 
        }
        return value.toString();
    }
}