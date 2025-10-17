package org.dmsextension.paperless.mail.fetch;

import jakarta.mail.*;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;

public class IMAPFetcher extends MailFetcher {
    private final Logger logger = LoggerFactory.getLogger(IMAPFetcher.class);

    private IMAPFetcher(@NotNull Builder builder) {
        this.setPassword(builder.password);
        this.setUser(builder.user);
        this.setMailServer(builder.mailServer);
    }

    @Override
    public Message[] fetch() throws MessagingException {
        return this.fetch("INBOX");
    }

    @Override
    public Message[] fetch(@NotNull String folder) throws MessagingException {
        return this.fetch(folder, new HashMap<>());
    }

    @Override
    public Message[] fetch(@NotNull String folder, @NotNull HashMap<String, String> query) throws MessagingException {
        this.logger.debug(String.format("Reading messages in folder %s", folder));
        Folder f = this.getStore().getFolder(folder);
        f.open(Folder.READ_WRITE);
        Message[] messages = f.getMessages();
        this.logger.debug(String.format("Read %s messages", messages.length));
        var filtered = this.filterMessages(messages, new HashMap<>());
        Message[] done = new Message[filtered.size()];
        for (int i = 0; i < filtered.size(); i++) {
            done[i] = filtered.get(i);
        }
        f.close();
        return done;
    }

    @Override
    public void moveToDone(Message[] messages) throws MessagingException {
        ArrayList<Folder> openedFolders = new ArrayList<>();
        for (var m : messages) {
            try {
                if (!openedFolders.contains(m.getFolder())) {
                    Folder f = m.getFolder();
                    f.open(Folder.READ_WRITE);
                    this.logger.debug("Opened folder" + f.getName());
                    openedFolders.add(f);
                }

                this.logger.debug("Moving message " + m.getSubject() + " to " + m.getFolder().getName() + "/Done");
                Folder subfolder = this.getStore().getFolder(m.getFolder().getName() + "/Done");
                if (!subfolder.exists()) {
                    this.logger.debug("Creating subfolder Done");
                    subfolder.create(Folder.HOLDS_MESSAGES);
                }
                if (!openedFolders.contains(subfolder)) {
                    subfolder.open(Folder.READ_WRITE);
                    this.logger.debug("Opened folder " + subfolder.getName());
                    openedFolders.add(subfolder);
                }

                this.logger.debug("Copying message...");
                m.getFolder().copyMessages(new Message[]{m}, subfolder);
                m.setFlag(Flags.Flag.DELETED, true);
                this.logger.debug("Moved message");
            } catch (Exception ex) {
                this.logger.info("Exception occurred while moving message " + m + ": " + ex);
            }
        }
        for (var f : openedFolders) {
            this.logger.debug("Closing folder " + f.getName());
            f.close();
        }
    }

    @Override
    public void connect() throws MessagingException {
        this.logger.debug("Connecting to IMAP server " + this.getMailServer() + "...");
        Properties props = new Properties();
        props.put("mail.store.protocol", "imap");
        props.put("mail.imap.host", this.getMailServer());
        props.put("mail.imap.port", "993");
        props.put("mail.imap.ssl.enable", "true");

        this.setSession(Session.getInstance(props));
        this.setStore(this.getSession().getStore());
        this.getStore().connect(this.getUser(), this.getPassword());
        this.logger.debug("Connected to IMAP server " + this.getMailServer());
    }

    @Override
    public void close() throws Exception {
        if (this.getSession() != null && this.getStore() != null && this.getStore().isConnected()) {
            this.getStore().close();
        } else {
            throw new IllegalStateException("IMAPFetcher not connected");
        }
    }

    public static class Builder {
        private String password;
        private String user;
        private String mailServer;

        public IMAPFetcher build() {
            return new IMAPFetcher(this);
        }

        public Builder user(@NotNull String user) {
            this.user = user;
            String domain = user.substring(user.lastIndexOf("@"));
            switch (domain) {
                case "@gmail.com":
                    this.mailServer = "imap.gmail.com";
                    break;
                case "@outlook.de":
                    this.mailServer = "outlook.office365.com";
                    break;
                default:
                    this.mailServer = "";
            }
            return this;
        }

        public Builder password(@NotNull String password) {
            this.password = password;
            return this;
        }
    }
}
