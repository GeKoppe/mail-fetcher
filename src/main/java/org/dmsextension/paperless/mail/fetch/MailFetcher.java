package org.dmsextension.paperless.mail.fetch;

import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.Store;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;

public abstract class MailFetcher implements IFetcher, AutoCloseable {
    private final Logger logger = LoggerFactory.getLogger(MailFetcher.class);
    private String user;
    private String password;
    private String mailServer;
    private Session session;
    private Store store;
    public MailFetcher() { }

    protected ArrayList<Message> filterMessages(@NotNull Message[] msg, HashMap<String, String> filter) {
        ArrayList<Message> filtered = new ArrayList<>();
        for (Message m : msg) {
            boolean fits = true;
            for (String key : filter.keySet()) {
                try {
                    switch (key) {
                        case "from":
                            fits = m.getFrom()[0].toString().equals(filter.get("key"));
                            break;
                    }
                } catch (Exception ex) {
                    this.logger.info("Exception while reading from message: " + ex);
                }
                if (!fits) {
                    this.logger.debug("Message doesn't fit filter " + key);
                    break;
                }
            }
            if (fits) filtered.add(m);
        }
        return filtered;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getMailServer() {
        return mailServer;
    }

    public void setMailServer(String mailServer) {
        this.mailServer = mailServer;
    }

    public Session getSession() {
        return session;
    }

    public void setSession(Session session) {
        this.session = session;
    }

    public Store getStore() {
        return store;
    }

    public void setStore(Store store) {
        this.store = store;
    }
}
