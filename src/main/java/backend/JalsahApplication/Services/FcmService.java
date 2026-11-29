package backend.JalsahApplication.Services;


import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@Slf4j
@Service
public class FcmService {

    private final boolean enabled;

    public FcmService(@Value("${app.firebase.credentials-path:}") String credentialsPath) {
        boolean ok = false;
        if (credentialsPath != null && !credentialsPath.isBlank() && Files.isReadable(Path.of(credentialsPath))) {
            try (InputStream in = Files.newInputStream(Path.of(credentialsPath))) {
                if (FirebaseApp.getApps().isEmpty()) {
                    FirebaseApp.initializeApp(FirebaseOptions.builder()
                            .setCredentials(GoogleCredentials.fromStream(in))
                            .build());
                }
                ok = true;
            } catch (Exception e) {
                log.error("Firebase initialization failed: {}", e.getMessage());
            }
        } else {
            log.warn("Firebase credentials not configured: push notifications are disabled");
        }
        this.enabled = ok;
    }

    public void send(String token, String title, String body, Map<String, String> data) {
        if (!enabled || token == null || token.isBlank()) {
            return;
        }
        try {
            Message.Builder builder = Message.builder()
                    .setToken(token)
                    .setNotification(com.google.firebase.messaging.Notification.builder()
                            .setTitle(title).setBody(body).build());
            if (data != null) {
                builder.putAllData(data);
            }
            FirebaseMessaging.getInstance().send(builder.build());
        } catch (Exception e) {
            log.warn("FCM send failed: {}", e.getMessage());
        }
    }
}
