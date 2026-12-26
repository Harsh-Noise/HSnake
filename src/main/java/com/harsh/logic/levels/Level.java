/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.harsh.logic.levels;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import dev.dirs.ProjectDirectories;

/**
 *
 * @author Harsh Noise
 */
public class Level {

    //0 = uncompressed
    //1 = zipped
    private static final int HLVL_VERSION = 1;

    //Name of the single file stored inside the zip archive.
    private static final String ZIP_ENTRY_NAME = "data.hlvl";
    
    //File path of saved levels
    static final ProjectDirectories PLATIND = ProjectDirectories.from("com", "HarshSoft", "HSnake");
    static final String LEVELDIRECTORY = PLATIND.dataLocalDir;
    //static String levelDirectory = System.getProperty("user.home") + "/.levels";

    String title;
    //String musicPath;
    String nameOne;
    int scoreOne;
    String nameTwo;
    int scoreTwo;
    String nameThree;
    int scoreThree;
    int isDefault;
    double length; //music lenth in miliseconds
    int bpm;
    int upb;    //updates per beat
    int size;   //side length of game
    int bombRate;   //bombs spawned per cherry
    int carRate;    //updates between car spawns
    double burgerRate;  //percent chance of burger spawns when collecting cherry
    double cherryRate;  //percent chance of cherry duplication
    boolean liz;    //spawns liz at the start
    boolean tad;    //spawns tad
    byte[] musicData;
    

    public Level(){
        nameOne = "SNK";
        scoreOne = 10000;
        nameTwo = "TAD";
        scoreTwo = 5000;
        nameThree = "LIZ";
        scoreThree = 2000;
    }

    public Level(File levelFile){
        //Called when importing lvls from filesystem
        loadLevelFile(levelFile);
    }

    public Level(String title, double length, int bpm, int upb, int size, int bombRate, int carRate, double burgerRate, double cherryRate, boolean liz, boolean tad, File oggFile) {
        //Constructor called by editor
        this();
        this.title = title;
        isDefault = 0;
        this.length = length;
        this.bpm = bpm;
        this.upb = upb;
        this.size = size;
        this.bombRate = bombRate;
        this.carRate = carRate;
        this.burgerRate = burgerRate;
        this.cherryRate = cherryRate;
        this.liz = liz;
        this.tad = tad;
        musicData = fileToByteArray(oggFile);
    }

    public InputStream getMIS(String musicPath){
        //System.out.println("Music path in MIS == null? " + (musicPath == null));
        return(getClass().getClassLoader().getResourceAsStream(musicPath));
    }

    public static InputStream getMIS(File oggFile) {
        try{
            return(new FileInputStream(oggFile));
        } catch (FileNotFoundException e) {
            System.out.println("[???] file not found " + oggFile.getAbsolutePath());
        }
        return(null);
    }
    
    
    public byte[] pathToByteArray(String musicPath){
        try (DataInputStream dis = new DataInputStream(getMIS(musicPath));){
            byte[] returnArray = dis.readAllBytes();
            return returnArray;
        } catch (IOException ex) {
            System.getLogger(Level.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return (new byte[0]);
        }
    }
    
    public byte[] fileToByteArray(File oggFile){
        try (DataInputStream dis = new DataInputStream(getMIS(oggFile));){
            byte[] returnArray = dis.readAllBytes();
            return returnArray;
        } catch (IOException ex) {
            System.getLogger(Level.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return (new byte[0]);
        }
    }

    public AudioInputStream convertByteArrayToAudioStream(byte[] audioData, AudioFormat format) {
        if (audioData == null) {
            return null;
        }
        ByteArrayInputStream bais = new ByteArrayInputStream(audioData);
        long frameLength = audioData.length / format.getFrameSize();
        return new AudioInputStream(bais, format, frameLength);
    }

    public boolean verifyOGG(String musicPath){
        try (InputStream mis = getMIS(musicPath)) {
            return startsWithOggS(mis);
        } catch (IOException ex) {
            System.getLogger(Level.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return(false);
        }
    }

    public static boolean verifyOGG(File file) {
        try (InputStream mis = getMIS(file)) {
            return startsWithOggS(mis);
        } catch (IOException ex) {
            System.getLogger(Level.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return (false);
        }
    }

    private static boolean startsWithOggS(InputStream in) throws IOException {
        if (in == null) {
            return false;
        }
        byte[] magic = in.readNBytes(4);
        boolean ok = magic.length == 4
                && magic[0] == 'O' && magic[1] == 'g' && magic[2] == 'g' && magic[3] == 'S';
        if (!ok) {
            System.out.println("[!!!] OggS header not found in file, are you sure this is an Ogg Vorbis music file?");
        }
        return ok;
    }
    
    public void overwriteLevelFile(){
        File outputDir = new File(LEVELDIRECTORY);
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }
        
        File output = new File(outputDir, title + ".hlvl");
        if (output.exists()) {
            output.delete();
        }
        
        exportLevelFile();
    }

    public void exportLevelFile(){
        File outputDir = new File(LEVELDIRECTORY);
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }

        //Creating unique file
        File output = new File(outputDir, title + ".hlvl");
        if (output.exists()) {
            System.out.println("File " + title + " exists!");
            int x = 0;
            while (output.exists()) {
                if(x == 100){
                    java.util.Random rand = new java.util.Random();
                    int newName = rand.nextInt();
                    System.out.println("[???] Too many repeat filenames! Assigning random file name: " + newName);
                    output = new File(outputDir, newName + ".hlvl");
                    break;
                }
                output = new File(outputDir, title + (x++) + ".hlvl");
            }
        }
        
        

        // The stream "stack", from the outside in:
        //   DataOutputStream  turns ints/doubles/strings into bytes
        //   ZipOutputStream   compresses those bytes into a zip entry
        //   FileOutputStream  writes the compressed bytes to disk
        //
        // try-with-resources closes everything automatically, even if an
        // exception is thrown halfway through. Closing the ZipOutputStream is
        // what writes the zip's directory at the end of the file, so a zip
        // that never gets closed is unreadable.
        try (InputStream in = new ByteArrayInputStream(musicData);
             ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(output));
             DataOutputStream dos = new DataOutputStream(zos)) {

            if (in.available() > 1000000) {
                System.out.print("Levels are easier to share with smaller filesizes. " + title + " is approximately ");
                System.out.printf("%.2g", (in.available() / 1000000.0));
                System.out.println(" megabytes.");
            }

            zos.setLevel(Deflater.BEST_COMPRESSION);
            // A zip can hold many files; we only store one. putNextEntry
            // says "everything written from now on belongs to this file".
            zos.putNextEntry(new ZipEntry(ZIP_ENTRY_NAME));

            dos.writeUTF("hlvl");   //magic numbers
            dos.writeInt(HLVL_VERSION);    //hlvl version

            dos.writeUTF(title);
            dos.writeDouble(length);    //length of the song in milliseconds
            dos.writeInt(isDefault);    //flag for the 5 default levels
            dos.writeUTF(nameOne);
            dos.writeInt(scoreOne);
            dos.writeUTF(nameTwo);
            dos.writeInt(scoreTwo);
            dos.writeUTF(nameThree);
            dos.writeInt(scoreThree);
            dos.writeInt(bpm);  //Song beats per minute
            dos.writeInt(upb);    //updates per beat
            dos.writeInt(size);   //side length of game
            dos.writeInt(bombRate);   //bombs spawned per cherry
            dos.writeInt(carRate);    //updates between car spawns
            dos.writeDouble(burgerRate);  //percent chance of burger spawns when collecting cherry
            dos.writeDouble(cherryRate);  //percent chance of cherry duplication
            dos.writeBoolean(liz);    //spawns liz at the start
            dos.writeBoolean(tad);    //spawns tad

            in.transferTo(dos);     //music goes last, so it runs to the end of the entry

            dos.flush();            // push everything down into the zip stream
            zos.closeEntry();       // finish this entry
        } catch (IOException ex) {
            System.getLogger(Level.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public final void loadLevelFile(File gameFile){
        if (gameFile == null || !gameFile.exists()) {
            System.out.println("[!!!] Settings file not found.");
            return;
        }

        // Reading mirrors writing: File -> (unzip) -> DataInputStream
        try (DataInputStream dis = new DataInputStream(openLevelStream(gameFile))) {
            if (!dis.readUTF().equals("hlvl")) {
                System.out.println("[???] Settings file is corrupted or unsupported.");
                return;
            }
            int version = dis.readInt();
            if (version != 0 && version != HLVL_VERSION) {
                System.out.println("[???] Unsupported hlvl version " + version);
                return;
            }

            title = dis.readUTF();
            length = dis.readDouble();
            isDefault = dis.readInt();
            nameOne = dis.readUTF();
            scoreOne = dis.readInt();
            nameTwo = dis.readUTF();
            scoreTwo = dis.readInt();
            nameThree = dis.readUTF();
            scoreThree = dis.readInt();
            bpm = dis.readInt();
            upb = dis.readInt();    //updates per beat
            size = dis.readInt();   //side length of game
            bombRate = dis.readInt();   //bombs spawned per cherry
            carRate = dis.readInt();    //updates between car spawns
            burgerRate = dis.readDouble();  //percent chance of burger spawns when collecting cherry
            cherryRate = dis.readDouble();  //percent chance of cherry duplication
            liz = dis.readBoolean();    //spawns liz at the start
            tad = dis.readBoolean();    //spawns tad

            // Read everything that's left. Do NOT size the array with
            // available(): on a ZipInputStream it returns only 1 or 0.
            musicData = dis.readAllBytes();
            
            System.out.println("Reading file " + title + " file version " + version);

        } catch (IOException e) {
            System.out.println("[!!!] Error reading settings file. Invalid or possibly corrupted.");
        }
    }

    /**
     * Opens a level file for reading, unzipping it if needed.
     * Zip files always start with the bytes 'P' 'K' 3 4, so we peek at the
     * first four bytes to tell new (zipped) files from old (version 0) ones.
     */
    private static InputStream openLevelStream(File file) throws IOException {
        BufferedInputStream in = new BufferedInputStream(new FileInputStream(file));
        try {
            in.mark(4);                     // remember this position...
            byte[] sig = in.readNBytes(4);
            in.reset();                     // ...and oldrewind to it

            boolean isZip = sig.length == 4
                    && sig[0] == 'P' && sig[1] == 'K' && sig[2] == 3 && sig[3] == 4;
            if (!isZip) {
                return in;                  // old uncompressed file
            }

            ZipInputStream zis = new ZipInputStream(in);
            // Move to the first (and only) entry. Reads after this return
            // that entry's uncompressed bytes, and hit end-of-stream at its end.
            if (zis.getNextEntry() == null) {
                throw new IOException("[!!!] Level archive is empty: " + file);
            }
            return zis;
        } catch (IOException e) {
            in.close();
            throw e;
        }
    }
    
    public static Level[] getDefaultLevels(){
        return(new Level[]{new LevelOne(), new LevelTwo(), new LevelThree(), new LevelFour(), new LevelFive()});
    }
    
    public static void initLevelFile(){
        try {
            Level[] levels = getDefaultLevels();
            for (Level level : levels) {
                level.exportLevelFile();
            }
            String content = "This is the levels file for HSnake, storing the campaign and custom levels you've made and downloaded. It can be safely deleted if you desire, and is automatically generated at launch if it does not already exist.";
            File output = new File(LEVELDIRECTORY, "readme.txt");
            Files.writeString(Paths.get(output.toURI()), content);
        } catch (IOException ex) {
            System.getLogger(Level.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    public static File[] importFiles(){
        System.out.println("Importing files from " + LEVELDIRECTORY);
        File folder = new File(LEVELDIRECTORY);
        File[] folderFiles = folder.listFiles();
        
        if (folderFiles == null) {
            initLevelFile();
            return(importFiles());
        }
        
        File[] prunedFiles = new File[folderFiles.length];
        
        int pointer = 0;
        for(File e : folderFiles){
            if(e.getName().endsWith(".hlvl")){
                prunedFiles[pointer] = e;
                pointer++;
            }
        }
        
        File[] levelFiles = new File[pointer];
        System.arraycopy(prunedFiles, 0, levelFiles, 0, pointer);
        
        return(levelFiles);
    }
    
    public LevelPackage toLevelPackage(int position){
        return new LevelPackage(title, nameOne, scoreOne, nameTwo, scoreTwo, nameThree, scoreThree, length, position);
    }

    public double getLength() {
        return length;
    }

    public String getTitle() {
        return title;
    }

    public int getDefault() {
        return isDefault;
    }

    public byte[] getMusicData() {
        return musicData;
    }

    public int getDelay() {
        return ((int) (1 / (bpm * upb * (1.0 / 60000.0))));
    }

    public int getBpm() {
        return bpm;
    }

    public int getUpb() {
        return upb;
    }

    public int getSize() {
        return size;
    }

    public int getBombRate() {
        return bombRate;
    }

    public int getCarRate() {
        return carRate;
    }

    public double getBurgerRate() {
        return burgerRate;
    }

    public double getCherryRate() {
        return cherryRate;
    }

    public boolean isLiz() {
        return liz;
    }

    public boolean isTad() {
        return tad;
    }

    public String getNameOne() {
        return nameOne;
    }

    public void setNameOne(String nameOne) {
        this.nameOne = nameOne;
    }

    public int getScoreOne() {
        return scoreOne;
    }

    public void setScoreOne(int scoreOne) {
        this.scoreOne = scoreOne;
    }

    public String getNameTwo() {
        return nameTwo;
    }

    public void setNameTwo(String nameTwo) {
        this.nameTwo = nameTwo;
    }

    public int getScoreTwo() {
        return scoreTwo;
    }

    public void setScoreTwo(int scoreTwo) {
        this.scoreTwo = scoreTwo;
    }

    public String getNameThree() {
        return nameThree;
    }

    public void setNameThree(String nameThree) {
        this.nameThree = nameThree;
    }

    public int getScoreThree() {
        return scoreThree;
    }

    public void setScoreThree(int scoreThree) {
        this.scoreThree = scoreThree;
    }

    public String[] getNames() {
        return (new String[]{nameOne, nameTwo, nameThree});
    }

    public int[] getScores() {
        return (new int[]{scoreOne, scoreTwo, scoreThree});
    }

}
