package org.dmsextension.paperless.mail.fetch;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;

import java.util.HashMap;

public interface IFetcher {
    Message[] fetch() throws MessagingException;
    Message[] fetch(String folder) throws MessagingException;
    Message[] fetch(String folder, HashMap<String, String> query) throws MessagingException;
    void connect() throws MessagingException;
    void moveToDone(Message[] messages) throws MessagingException;
}
