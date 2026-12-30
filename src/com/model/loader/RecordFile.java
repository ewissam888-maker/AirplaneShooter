package com.model.loader;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.JsonReader;

public class RecordFile {

    private final FileHandle file;
    private int record;

    public RecordFile(FileHandle file) {
        this.file = file;
        if (file.exists()) {
        	try {
        	    record = new JsonReader().parse(file).getInt("record", 0);
        	} catch (RuntimeException e) {
        	    System.err.println("record.json illisible, record remis à 0.");
        	}
        }
    }

    public int getRecord() { return record; }

    public void save(int score) {
        if (score <= record) return;
        record = score;
        file.writeString("{ \"record\": " + record + " }", false, "UTF-8");
    }
}
