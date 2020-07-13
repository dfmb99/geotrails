package com.example.geotrails.UI;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.Game.QuestionDTO;
import com.example.geotrails.Utils.Game.QuizzDTO;
import com.example.geotrails.Utils.TimerTask;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class Activity_Quiz extends AppCompatActivity {

    private long quizCode;
    private List<Long> questions;
    private int counter, rightAnswer, correctAnswers, wrongAnswers;

    private String retrievedToken, actualUser;

    AlertDialog.Builder dialog;

    private Button answer1, answer2, answer3, answer4;
    private TextView question, answerCounter;
    Gson g;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.quiz);
        this.g = new Gson();

        SharedPreferences sharedPref = this.getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        actualUser = sharedPref.getString("USER", "");
        retrievedToken = sharedPref.getString("TOKEN", "");

        dialog = new AlertDialog.Builder(Activity_Quiz.this);

        counter = correctAnswers = wrongAnswers = 0;

        question = findViewById(R.id.question);
        answer1 = findViewById(R.id.answer1);
        answer2 = findViewById(R.id.answer2);
        answer3 = findViewById(R.id.answer3);
        answer4 = findViewById(R.id.answer4);
        answerCounter = findViewById(R.id.answer_counter);

        Intent intentLink = getIntent();
        boolean isLink = String.valueOf(intentLink.getData()).toLowerCase().contains("geotrails.oa.r.appspot.com/quiz");
        if (actualUser != "" && isLink) {
            quizCode = Long.parseLong(String.valueOf(intentLink.getData()).split("/")[4]);
            loadQuiz();
        } else if (actualUser == "") {
            startActivityForResult(new Intent(this, Activity_Login.class), 0);
        } else {
            if (getIntent().hasExtra("QUIZZ_ID")) {
                quizCode = getIntent().getLongExtra("QUIZZ_ID", -1);
                loadQuiz();
            } else
                Toast.makeText(this, "No data", Toast.LENGTH_SHORT).show();
        }

    }

    private void loadQuiz() {
        question.setVisibility(View.INVISIBLE);
        answer1.setVisibility(View.INVISIBLE);
        answer2.setVisibility(View.INVISIBLE);
        answer3.setVisibility(View.INVISIBLE);
        answer4.setVisibility(View.INVISIBLE);
        answerCounter.setVisibility(View.INVISIBLE);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        MyTaskParams params = new MyTaskParams("/rest/quizz/" + quizCode, HttpMethod.GET, "", headers, QuizzDTO.class);

        try {
            ResponseEntity<QuizzDTO> r = new RestTask<QuizzDTO>().execute(params).get();

            if (r.getStatusCode().value() == 200) {

                questions = r.getBody().getQuestions();
                question.setVisibility(View.VISIBLE);
                answerCounter.setVisibility(View.VISIBLE);
                generateQuestion(questions.get(counter));

            } else if (r.getStatusCode().value() == 404) {
                Toast.makeText(this, getResources().getString(R.string.NoQuizzCode, String.valueOf(quizCode)), Toast.LENGTH_LONG).show();
                this.finish();
            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(this, String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
                this.finish();
            }

        } catch (ExecutionException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @SuppressLint("StringFormatMatches")
    private void generateQuestion(Long questionId) {

        recolorButtons();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        MyTaskParams params = new MyTaskParams("/rest/question/" + questionId, HttpMethod.GET, "", headers, QuestionDTO.class);

        try {
            ResponseEntity<QuestionDTO> r = new RestTask<QuestionDTO>().execute(params).get();

            if (r.getStatusCode().value() == 200) {

                QuestionDTO q = r.getBody();
                rightAnswer = q.getRight();
                int questionsSize = q.getAnswers().size();

                question.setText(q.getQuestion());
                if (questionsSize >= 1) {
                    answer1.setVisibility(View.VISIBLE);
                    answer1.setText(q.getAnswers().get(0));
                } else
                    answer1.setVisibility(View.INVISIBLE);
                if (questionsSize >= 2) {
                    answer2.setVisibility(View.VISIBLE);
                    answer2.setText(q.getAnswers().get(1));
                } else
                    answer2.setVisibility(View.INVISIBLE);
                if (questionsSize >= 3) {
                    answer3.setVisibility(View.VISIBLE);
                    answer3.setText(q.getAnswers().get(2));
                } else
                    answer3.setVisibility(View.INVISIBLE);
                if (questionsSize >= 4) {
                    answer4.setVisibility(View.VISIBLE);
                    answer4.setText(q.getAnswers().get(3));
                } else
                    answer4.setVisibility(View.INVISIBLE);
                answerCounter.setText(String.format("Pergunta %d/%d", counter + 1, questions.size()));

                counter++;

                eventListeners();

            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                Toast.makeText(this, String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }
    }

    private void blockAllAnswers() {
        TimerTask.blockButton(answer1, 2000);
        TimerTask.blockButton(answer2, 2000);
        TimerTask.blockButton(answer3, 2000);
        TimerTask.blockButton(answer4, 2000);
    }

    private void recolorButtons() {
        answer1.setBackground(getDrawable(R.drawable.button_round_green));
        answer2.setBackground(getDrawable(R.drawable.button_round_green));
        answer3.setBackground(getDrawable(R.drawable.button_round_green));
        answer4.setBackground(getDrawable(R.drawable.button_round_green));
    }

    @SuppressLint("ResourceType")
    private void eventListeners() {

        final Handler handler = new Handler();

        answer1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                blockAllAnswers();
                if (rightAnswer == 0) {
                    Toast.makeText(Activity_Quiz.this, getResources().getString(R.string.rightAnswer), Toast.LENGTH_LONG).show();
                    correctAnswers++;
                } else {
                    answer1.setBackground(getDrawable(R.drawable.button_round_red));
                    wrongAnswers++;
                    Toast.makeText(Activity_Quiz.this, getResources().getString(R.string.wrongAnswer), Toast.LENGTH_LONG).show();
                }

                handler.postDelayed(new Runnable() {
                    public void run() {
                        if (counter < questions.size())
                            generateQuestion(questions.get(counter));
                        else
                            endOfQuiz();
                    }
                }, 2000);   //5 seconds
            }
        });

        answer2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                blockAllAnswers();
                if (rightAnswer == 1) {
                    Toast.makeText(Activity_Quiz.this, getResources().getString(R.string.rightAnswer), Toast.LENGTH_LONG).show();
                    correctAnswers++;
                } else {
                    answer2.setBackground(getDrawable(R.drawable.button_round_red));
                    wrongAnswers++;
                    Toast.makeText(Activity_Quiz.this, getResources().getString(R.string.wrongAnswer), Toast.LENGTH_LONG).show();
                }

                handler.postDelayed(new Runnable() {
                    public void run() {
                        if (counter < questions.size())
                            generateQuestion(questions.get(counter));
                        else
                            endOfQuiz();
                    }
                }, 2000);   //5 seconds
            }
        });

        answer3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                blockAllAnswers();
                if (rightAnswer == 2) {
                    Toast.makeText(Activity_Quiz.this, getResources().getString(R.string.rightAnswer), Toast.LENGTH_LONG).show();
                    correctAnswers++;
                } else {
                    answer3.setBackground(getDrawable(R.drawable.button_round_red));
                    wrongAnswers++;
                    Toast.makeText(Activity_Quiz.this, getResources().getString(R.string.wrongAnswer), Toast.LENGTH_LONG).show();
                }

                handler.postDelayed(new Runnable() {
                    public void run() {
                        if (counter < questions.size())
                            generateQuestion(questions.get(counter));
                        else
                            endOfQuiz();
                    }
                }, 2000);   //5 seconds
            }
        });

        answer4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                blockAllAnswers();
                if (rightAnswer == 3) {
                    Toast.makeText(Activity_Quiz.this, getResources().getString(R.string.rightAnswer), Toast.LENGTH_LONG).show();
                    correctAnswers++;
                } else {
                    answer4.setBackground(getDrawable(R.drawable.button_round_red));
                    wrongAnswers++;
                    Toast.makeText(Activity_Quiz.this, getResources().getString(R.string.wrongAnswer), Toast.LENGTH_LONG).show();
                }

                handler.postDelayed(new Runnable() {
                    public void run() {
                        if (counter < questions.size())
                            generateQuestion(questions.get(counter));
                        else
                            endOfQuiz();
                    }
                }, 2000);   //5 seconds
            }
        });
    }

    private void endOfQuiz() {
        View quizView = getLayoutInflater().inflate(R.layout.dialog_quiz_end, null);
        TextView score = quizView.findViewById(R.id.quiz_result);
        score.setText(getString(R.string.quizzfinalResults, correctAnswers, wrongAnswers));

        dialog.setView(quizView)
                .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        dialog.dismiss();
                    }
                });

        AlertDialog quizDialog = dialog.create();
        quizDialog.show();

        Activity_Quiz.this.finish();
    }
}