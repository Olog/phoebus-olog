/*
 * Copyright (c) 2010-2020 Brookhaven National Laboratory
 * Copyright (c) 2010-2020 Helmholtz-Zentrum Berlin für Materialien und Energie GmbH
 * All rights reserved. Use is subject to license terms and conditions.
 */
package org.phoebus.olog.entity;

import org.springframework.core.io.InputStreamSource;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * An object describing a log entry attachment.
 *
 * @author Kunal Shroff
 *
 */
public class Attachment implements Comparable<Attachment>
{
    private String id;
    private String filename;
    private String fileMetadataDescription;

    /**
     * User defined display name for the attachment. If not set, the filename will be used as the display name.
     */
    private String displayName;

    @JsonIgnore
    private InputStreamSource attachment;

    private String checksum;

    /**
     * Creates a new instance of Attachment.
     */
    public Attachment()
    {

    }

    @Override
    public boolean equals(Object other) {
        if(other == null || !other.getClass().isAssignableFrom(Attachment.class)){
            return false;
        }
        if(id != null && ((Attachment)other).id != null){
            return id.equals(((Attachment)other).id);
        }
        return false;
    }

    @Override
    public int hashCode(){
        if(id != null){
            return id.hashCode();
        }
        return 0;
    }

     @Override
    public int compareTo(Attachment other) {
        if (this.filename == null && other.filename == null) {
            return 0;
        }
        if (this.filename == null) {
            return -1;
        }
        if (other.filename == null) {
            return 1;
        }

        return this.filename.compareToIgnoreCase(other.filename);
    }

    /**
     * Creates a new instance of Attachment.
     * @param id The unique attachment id.
     * @param attachment - {@link InputStreamSource} to the attachment file
     * @param filename - the attachment file name
     * @param fileMetadataDescription - the attachment file metadata
     * @param displayName - the user defined display name for the attachment. If null, the filename will be used as the display name.
     */
    public Attachment(String id, InputStreamSource attachment, String filename, String fileMetadataDescription, String displayName)
    {
        this.id = id;
        this.attachment = attachment;
        this.filename = filename;
        this.fileMetadataDescription = fileMetadataDescription;
        applyDisplayName(displayName);
    }

    /**
     * Getter for attachment id
     *
     * @return attachment id
     */
    public String getId()
    {
        return id;
    }

    /**
     * Setter for attachment id
     *
     * @param id - the id for the attachment
     */
    public void setId(String id)
    {
        this.id = id;
    }

    /**
     * An input stream to the attachment
     *
     * @return attachment input stream
     */
    public InputStreamSource getAttachment()
    {
        return attachment;
    }

    /**
     * Setter for attachment{@link InputStreamSource}.
     *
     * @param attachment - attachment {@link InputStreamSource}
     */
    public void setAttachment(InputStreamSource attachment)
    {
        this.attachment = attachment;
    }

    /**
     * Getter for file name
     *
     * @return the attachment file name
     */
    public String getFilename()
    {
        return filename;
    }

    /**
     * Setter for attachment file name
     *
     * @param filename - attachment filename
     */
    public void setFilename(String filename)
    {
        this.filename = filename;
    }

    /**
     * Getter for attachment file metadata
     *
     * @return attachement file metadata
     */
    public String getFileMetadataDescription()
    {
        return fileMetadataDescription;
    }

    /**
     * Setter for attachment file metadata
     *
     * @param fileMetadataDescription - metadata description
     */
    public void setFileMetadataDescription(String fileMetadataDescription)
    {
        this.fileMetadataDescription = fileMetadataDescription;
    }

    public String getChecksum() {
        return checksum;
    }

    public void setChecksum(String checksum) {
        this.checksum = checksum;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Sets the display name, falling back to the filename if none is specified. Kept separate from
     * {@link #setDisplayName(String)} as deserialization may call that before the filename is set.
     *
     * @param displayName - the user defined display name. If null or empty, the filename will be used.
     */
    public final void applyDisplayName(String displayName) {
        this.displayName = (displayName == null || displayName.isEmpty()) ? filename : displayName;
    }

    @Override
    public String toString(){
        return "id=" + id + ", filename=" + filename + ", fileMetadataDescription=" + fileMetadataDescription + ", displayName=" + displayName;
    }
}
