package org.dmsextension.paperless.mail.fetch;

import jakarta.mail.*;
import org.dmsextension.paperless.client.PaperlessClient;
import org.dmsextension.paperless.mail.cache.SystemCache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;

public class FetchWorker implements Runnable {
    private final Logger logger = LoggerFactory.getLogger(FetchWorker.class);
    private final PaperlessClient client = new PaperlessClient.Builder()
            .user(SystemCache.getEnvironmentCacheValue("PAPERLESS_USER"))
            .password(SystemCache.getEnvironmentCacheValue("PAPERLESS_PW"))
            .protocol(SystemCache.getEnvironmentCacheValue("PAPERLESS_PROTOCOL"))
            .host(SystemCache.getEnvironmentCacheValue("PAPERLESS_HOST"))
            .port(SystemCache.getEnvironmentCacheValue("PAPERLESS_PORT"))
            .build();

    public FetchWorker() { }
    @Override
    public void run() {
        String configuredFolders = SystemCache.getEnvironmentCacheValue("IMAP_FOLDERS");
        String[] fetchFolders = configuredFolders.split("¶");
        this.logger.debug("Fetching messages from folders " + Arrays.toString(fetchFolders));

        try (IMAPFetcher f = new IMAPFetcher.Builder()
                .user(SystemCache.getEnvironmentCacheValue("IMAP_EMAIL"))
                .password(SystemCache.getEnvironmentCacheValue("IMAP_PASSWORD"))
                .build()) {
            f.connect();
            for (String folder : fetchFolders) {
                Message[] msg = f.fetch(folder);
                this.logger.debug("Found " + msg.length + " messages in folder " + folder);
                for (var m : msg) this.upload(m);
                f.moveToDone(msg);
            }
        } catch (Exception ex) {
            this.logger.info("Exception occurred while fetching messages: " + ex);
        }
    }

    private boolean upload(Message message) throws MessagingException, IOException {
        boolean result = true;
        if (!message.getFolder().isOpen()) message.getFolder().open(Folder.READ_WRITE);
        if (!message.isMimeType("multipart/*")) {
            this.logger.debug("Message is not a multipart message, cannot upload");
            return false;
        }
        Multipart part = (Multipart) message.getContent();
        for (int i = 0; i < part.getCount(); i++) {
            BodyPart bp = part.getBodyPart(i);
            String disposition = bp.getDisposition();

            if (disposition != null && (disposition.equalsIgnoreCase(Part.ATTACHMENT) || disposition.equalsIgnoreCase(Part.INLINE))) {
                String tmpDir = System.getProperty("java.io.tmpdir");
                String fileName = bp.getFileName();
                if (fileName == null) {
                    this.logger.debug("Filename does not exist, continuing");
                    continue;
                }
                if (!fileName.substring(fileName.lastIndexOf(".")).equals(".pdf")) {
                    this.logger.debug(String.format("File %s is not a pdf, not uploading", fileName));
                    continue;
                }
                this.logger.debug("Extracting file " + fileName);
                InputStream is = bp.getInputStream();

                File file = new File(tmpDir + fileName);
                try (FileOutputStream fos = new FileOutputStream(file)) {
                    byte[] buf = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = is.read(buf)) != -1) {
                        fos.write(buf, 0, bytesRead);
                    }
                } catch (Exception ex) {
                    this.logger.debug("Exception while reading file: " + ex);
                    result = false;
                    continue;
                }
                is.close();

                this.logger.debug("Successfully read file, continuing");
                try {
                    if (!this.client.uploadDocument(file).isEmpty()) {
                        this.logger.debug("Successfully uploaded file");
                        result = true;
                    }
                } catch (Exception ex) {
                    this.logger.info("Exception while uploading file: " + ex);
                    result = false;
                    continue;
                }
                if (file.exists()) file.delete();
            }
        }
        message.getFolder().close();
        return result;
    }
}
