package edu.gsu.cis3270.airline.common;

// Stores information required for password recovery
public class RecoveryVO extends VO {

    private String securityQuestion;
    private String securityAnswer;

    public String getSecurityQuestion() {
        return securityQuestion;
    }

    public void setSecurityQuestion(String securityQuestion) {
        this.securityQuestion = securityQuestion;
    }

    public String getSecurityAnswer() {
        return securityAnswer;
    }

    public void setSecurityAnswer(String securityAnswer) {
        this.securityAnswer = securityAnswer;
    }
}