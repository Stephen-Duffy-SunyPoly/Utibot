package uti.bot;

import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.utils.FileUpload;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;

public class Problem {
    private String name;

    private boolean higherIsBetter;

    private final boolean subjective;

    private String infoFileLink;

    private String judgePythonProgramPath;

    private final long scoringOrArchiveChannelId;

    public Problem(String name, boolean higherIsBetter, boolean subjective, String infoFileLink, String judgePythonProgramPath, long scoringOrArchiveChannelId){
        this.name = name;
        this.higherIsBetter = higherIsBetter;
        this.subjective = subjective;
        this.infoFileLink = infoFileLink;
        this.judgePythonProgramPath = judgePythonProgramPath;
        this.scoringOrArchiveChannelId = scoringOrArchiveChannelId;
        if(subjective && scoringOrArchiveChannelId == 0){
            throw new RuntimeException("Subjective problems must have an associated channel");
        }
    }

    public Problem(JSONObject json){
        name = json.getString("name");
        higherIsBetter = json.getBoolean("higher-is-better");
        subjective = json.getBoolean("subjective");
        infoFileLink = json.getString("info-file-link");
        judgePythonProgramPath = json.getString("judge-program-path");
        scoringOrArchiveChannelId = json.getLong("subjective-channel");
    }

    public JSONObject asJSON(){
        JSONObject json = new JSONObject();
        json.put("name",name);
        json.put("higher-is-better",higherIsBetter);
        json.put("subjective",subjective);
        json.put("info-file-link",infoFileLink);
        json.put("judge-program-path",judgePythonProgramPath);
        json.put("subjective-channel", scoringOrArchiveChannelId);
        return json;
    }

    @Override
    public String toString() {
        return "Problem{" +
                "subjective=" + subjective +
                ", higherIsBetter=" + higherIsBetter +
                ", name='" + name + '\'' +
                '}';
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        //change the name of the folder!
        Path originalFolder = new File("problems/"+this.name+"/").getAbsoluteFile().toPath();
        Path newFolder = new File("problems/"+name+"/").getAbsoluteFile().toPath();
        try {
            Files.move(originalFolder,newFolder);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        this.name = name;
        ProblemManager.getInstance().save();
    }

    public boolean isHigherIsBetter() {
        return higherIsBetter;
    }

    public void setHigherIsBetter(boolean higherIsBetter) {
        this.higherIsBetter = higherIsBetter;
    }

    public String getInfoFileLink() {
        return infoFileLink;
    }

    public void setInfoFileLink(String infoFileLink) {
        this.infoFileLink = infoFileLink;
    }

    public String getJudgePythonProgramPath() {
        return judgePythonProgramPath;
    }

    public void setJudgePythonProgramPath(String judgePythonProgramPath) {
        this.judgePythonProgramPath = judgePythonProgramPath;
    }

    public boolean isSubjective() {
        return subjective;
    }

    public long getScoringOrArchiveChannelId() {
        return scoringOrArchiveChannelId;
    }

    public MessageChannel getScoringChannel(){
        if(scoringOrArchiveChannelId == 0){
            return null;
        }
        return Main.competitionServer.getTextChannelById(scoringOrArchiveChannelId);
    }

    public void displayProblem(MessageChannel channel){
        try {
            FileUpload file = FileUpload.fromData(URI.create(infoFileLink).toURL().openStream(),name+".zip");
            channel.sendMessage("# "+name+"\n- Scoring type: "+(subjective?"subjective":"automatic")+"\n- Score ranking: "+(higherIsBetter?"Higher is better":"Lower is better"))
                    .addFiles(file)
                    .queue();
        } catch (IOException e) {
            channel.sendMessage("The file for "+name+" has an expired link. Discord file links are only valid for 24 hours, it is likely that this file was uploaded before then.").queue();
        }
    }
}
