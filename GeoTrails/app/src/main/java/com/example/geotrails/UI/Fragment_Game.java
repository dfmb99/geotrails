package com.example.geotrails.UI;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;

import com.example.geotrails.Network.MyTaskParams;
import com.example.geotrails.Network.RestTask;
import com.example.geotrails.R;
import com.example.geotrails.Utils.Game.QuestionDTO;
import com.example.geotrails.Utils.TimerTask;
import com.example.geotrails.Utils.UserUtil;
import com.example.geotrails.Utils.UserUtilList;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Base64;
import java.util.Collections;
import java.util.List;

public class Fragment_Game extends Fragment {

    View mView;
    LayoutInflater inflater;
    ViewGroup container;
    Button playGame;
    LinearLayout linearLayout;
    AlertDialog.Builder dialog;
    private List<Long> questions;
    private Button answer1, answer2, answer3, answer4;
    private TextView question, answerCounter, player1, player1_score, player2, player2_score, player3, player3_score;
    private int counter, rightAnswer, correctAnswers, wrongAnswers;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if (mView != null)
            return mView;
        mView = inflater.inflate(R.layout.page_game, container, false);
        dialog = new AlertDialog.Builder(getActivity());
        playGame = mView.findViewById(R.id.play_game);
        linearLayout = mView.findViewById(R.id.linearlayout);
        player1 = mView.findViewById(R.id.player1);
        player1_score = mView.findViewById(R.id.player1_score);
        player2 = mView.findViewById(R.id.player2);
        player2_score = mView.findViewById(R.id.player2_score);
        player3 = mView.findViewById(R.id.player3);
        player3_score = mView.findViewById(R.id.player3_score);
        playGameListener();
        getUsersScore();
        return mView;
    }

    private void playGameListener() {
        playGame.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                playGame.setEnabled(false);
                getGame();
            }
        });
    /*
        playGame.postDelayed(new Runnable() {
            @Override
            public void run() {
                playGame.setEnabled(true);
            }
        }, 5000);*/
    }


    private void getGame() {
        SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        String retrievedToken = sharedPref.getString("TOKEN", "");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        MyTaskParams params = new MyTaskParams("/rest/game/", HttpMethod.GET, String.valueOf(10), headers, List.class);
        try {
            ResponseEntity<List<Long>> r = new RestTask<List<Long>>().execute(params).get();

            if (r.getStatusCode().value() == 200) {
                counter = correctAnswers = wrongAnswers = 0;
                questions = r.getBody();
                linearLayout.removeView(mView);
                mView = getLayoutInflater().inflate(R.layout.quiz, null);
                linearLayout.addView(mView);
                question = mView.findViewById(R.id.question);
                answer1 = mView.findViewById(R.id.answer1);
                answer2 = mView.findViewById(R.id.answer2);
                answer3 = mView.findViewById(R.id.answer3);
                answer4 = mView.findViewById(R.id.answer4);
                answerCounter = mView.findViewById(R.id.answer_counter);
                question.setVisibility(View.VISIBLE);
                answerCounter.setVisibility(View.VISIBLE);
                generateQuestion(Long.parseLong(String.format("%.0f", Double.parseDouble(String.valueOf(questions.get(counter))))));
            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                if (!obj.isJsonNull())
                    Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
            System.exit(1);
        }
    }

    private void generateQuestion(Long questionId) {

        recolorButtons();
        SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        String retrievedToken = sharedPref.getString("TOKEN", "");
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
                Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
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
        answer1.setBackground(getActivity().getDrawable(R.drawable.button_round_green));
        answer2.setBackground(getActivity().getDrawable(R.drawable.button_round_green));
        answer3.setBackground(getActivity().getDrawable(R.drawable.button_round_green));
        answer4.setBackground(getActivity().getDrawable(R.drawable.button_round_green));
    }

    @SuppressLint("ResourceType")
    private void eventListeners() {

        final Handler handler = new Handler();

        answer1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                blockAllAnswers();
                if (rightAnswer == 0) {
                    Toast.makeText(getActivity(), getResources().getString(R.string.rightAnswer), Toast.LENGTH_LONG).show();
                    correctAnswers++;
                } else {
                    answer1.setBackground(getActivity().getDrawable(R.drawable.button_round_red));
                    wrongAnswers++;
                    //Toast.makeText(getActivity(), getResources().getString(R.string.wrongAnswer), Toast.LENGTH_LONG).show();
                }

                handler.postDelayed(new Runnable() {
                    @RequiresApi(api = Build.VERSION_CODES.O)
                    public void run() {
                        if (wrongAnswers > 0) {
                            dialog.setTitle("Errou uma resposta, jogo acabou!");
                            View v = getLayoutInflater().inflate(R.layout.dialog_game_finish, null);
                            TextView msg = v.findViewById(R.id.error_message);
                            msg.setText(String.format("Pontuação do jogo: %d", correctAnswers));
                            dialog.setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                                @RequiresApi(api = Build.VERSION_CODES.O)
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    finishGame();
                                }
                            });
                            dialog.setView(v);
                            dialog.show();
                        } else if (counter < questions.size())
                            generateQuestion(Long.parseLong(String.format("%.0f", Double.parseDouble(String.valueOf(questions.get(counter))))));
                        else {
                            dialog.setTitle("Parabéns chegou ao fim do jogo!");
                            View v = getLayoutInflater().inflate(R.layout.dialog_game_finish, null);
                            TextView msg = v.findViewById(R.id.error_message);
                            msg.setText(String.format("Pontuação do jogo: %d", correctAnswers));
                            dialog.setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                                @RequiresApi(api = Build.VERSION_CODES.O)
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    finishGame();
                                }
                            });
                            dialog.setView(v);
                            dialog.show();
                        }
                    }
                }, 2000);   //5 seconds
            }
        });

        answer2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                blockAllAnswers();
                if (rightAnswer == 1) {
                    Toast.makeText(getActivity(), getResources().getString(R.string.rightAnswer), Toast.LENGTH_LONG).show();
                    correctAnswers++;
                } else {
                    answer2.setBackground(getActivity().getDrawable(R.drawable.button_round_red));
                    wrongAnswers++;
                    Toast.makeText(getActivity(), getResources().getString(R.string.wrongAnswer), Toast.LENGTH_LONG).show();
                }

                handler.postDelayed(new Runnable() {
                    @RequiresApi(api = Build.VERSION_CODES.O)
                    public void run() {
                        if (wrongAnswers > 0) {
                            dialog.setTitle("Errou uma resposta, jogo acabou!");
                            View v = getLayoutInflater().inflate(R.layout.dialog_game_finish, null);
                            TextView msg = v.findViewById(R.id.error_message);
                            msg.setText(String.format("Pontuação do jogo: %d", correctAnswers));
                            dialog.setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                                @RequiresApi(api = Build.VERSION_CODES.O)
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    finishGame();
                                }
                            });
                            dialog.setView(v);
                            dialog.show();
                        } else if (counter < questions.size())
                            generateQuestion(Long.parseLong(String.format("%.0f", Double.parseDouble(String.valueOf(questions.get(counter))))));
                        else {
                            dialog.setTitle("Parabéns chegou ao fim do jogo!");
                            View v = getLayoutInflater().inflate(R.layout.dialog_game_finish, null);
                            TextView msg = v.findViewById(R.id.error_message);
                            msg.setText(String.format("Pontuação do jogo: %d", correctAnswers));
                            dialog.setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                                @RequiresApi(api = Build.VERSION_CODES.O)
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    finishGame();
                                }
                            });
                            dialog.setView(v);
                            dialog.show();
                        }
                    }
                }, 2000);   //5 seconds
            }
        });

        answer3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                blockAllAnswers();
                if (rightAnswer == 2) {
                    Toast.makeText(getActivity(), getResources().getString(R.string.rightAnswer), Toast.LENGTH_LONG).show();
                    correctAnswers++;
                } else {
                    answer3.setBackground(getActivity().getDrawable(R.drawable.button_round_red));
                    wrongAnswers++;
                    Toast.makeText(getActivity(), getResources().getString(R.string.wrongAnswer), Toast.LENGTH_LONG).show();
                }

                handler.postDelayed(new Runnable() {
                    @RequiresApi(api = Build.VERSION_CODES.O)
                    public void run() {
                        if (wrongAnswers > 0) {
                            dialog.setTitle("Errou uma resposta, jogo acabou!");
                            View v = getLayoutInflater().inflate(R.layout.dialog_game_finish, null);
                            TextView msg = v.findViewById(R.id.error_message);
                            msg.setText(String.format("Pontuação do jogo: %d", correctAnswers));
                            dialog.setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                                @RequiresApi(api = Build.VERSION_CODES.O)
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    finishGame();
                                }
                            });
                            dialog.setView(v);
                            dialog.show();
                        } else if (counter < questions.size())
                            generateQuestion(Long.parseLong(String.format("%.0f", Double.parseDouble(String.valueOf(questions.get(counter))))));
                        else {
                            dialog.setTitle("Parabéns chegou ao fim do jogo!");
                            View v = getLayoutInflater().inflate(R.layout.dialog_game_finish, null);
                            TextView msg = v.findViewById(R.id.error_message);
                            msg.setText(String.format("Pontuação do jogo: %d", correctAnswers));
                            dialog.setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                                @RequiresApi(api = Build.VERSION_CODES.O)
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    finishGame();
                                }
                            });
                            dialog.setView(v);
                            dialog.show();
                        }
                    }
                }, 2000);   //5 seconds
            }
        });

        answer4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                blockAllAnswers();
                if (rightAnswer == 3) {
                    Toast.makeText(getActivity(), getResources().getString(R.string.rightAnswer), Toast.LENGTH_LONG).show();
                    correctAnswers++;
                } else {
                    answer4.setBackground(getActivity().getDrawable(R.drawable.button_round_red));
                    wrongAnswers++;
                    Toast.makeText(getActivity(), getResources().getString(R.string.wrongAnswer), Toast.LENGTH_LONG).show();
                }

                handler.postDelayed(new Runnable() {
                    @RequiresApi(api = Build.VERSION_CODES.O)
                    public void run() {
                        if (wrongAnswers > 0) {
                            dialog.setTitle("Errou uma resposta, jogo acabou!");
                            View v = getLayoutInflater().inflate(R.layout.dialog_game_finish, null);
                            TextView msg = v.findViewById(R.id.error_message);
                            msg.setText(String.format("Pontuação do jogo: %d", correctAnswers));
                            dialog.setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                                @RequiresApi(api = Build.VERSION_CODES.O)
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    finishGame();
                                }
                            });
                            dialog.setView(v);
                            dialog.show();
                        } else if (counter < questions.size())
                            generateQuestion(Long.parseLong(String.format("%.0f", Double.parseDouble(String.valueOf(questions.get(counter))))));
                        else {
                            dialog.setTitle("Parabéns chegou ao fim do jogo!");
                            View v = getLayoutInflater().inflate(R.layout.dialog_game_finish, null);
                            TextView msg = v.findViewById(R.id.error_message);
                            msg.setText(String.format("Pontuação do jogo: %d", correctAnswers));
                            dialog.setPositiveButton("Confirm", new DialogInterface.OnClickListener() {
                                @RequiresApi(api = Build.VERSION_CODES.O)
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    finishGame();
                                }
                            });
                            dialog.setView(v);
                            dialog.show();
                        }
                    }
                }, 2000);   //5 seconds
            }
        });
    }

    private void getUsersScore() {
        SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        String retrievedToken = sharedPref.getString("TOKEN", "");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);

        MyTaskParams params = new MyTaskParams("/rest/user/all", HttpMethod.GET, "?order=score&orderDir=DESC", headers, UserUtilList.class);
        try {
            ResponseEntity<UserUtilList> r = new RestTask<UserUtilList>().execute(params).get();

            if (r.getStatusCode().value() == 200) {
                UserUtil[] listUsers = r.getBody().getContents();

                player1.setText(listUsers[0].getUsername());
                player2.setText(listUsers[1].getUsername());
                player3.setText(listUsers[2].getUsername());
                player1_score.setText(String.valueOf(listUsers[0].getScore()));
                player2_score.setText(String.valueOf(listUsers[1].getScore()));
                player3_score.setText(String.valueOf(listUsers[2].getScore()));
            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                if (!obj.isJsonNull())
                    Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
            System.exit(1);
        }
    }


    @RequiresApi(api = Build.VERSION_CODES.O)
    private void finishGame() {
        linearLayout.removeView(mView);
        mView = getLayoutInflater().inflate(R.layout.page_game, null);

        SharedPreferences sharedPref = getActivity().getSharedPreferences("GeoTrails", Context.MODE_PRIVATE);
        String retrievedToken = sharedPref.getString("TOKEN", "");
        String actualUser = sharedPref.getString("USER", "");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.add("User-Agent", "android");
        headers.add("Authorization", retrievedToken);
        String userEncoded = Base64.getUrlEncoder().encodeToString(actualUser.getBytes());

        MyTaskParams params = new MyTaskParams("/rest/game/", HttpMethod.PUT, userEncoded + "/" + correctAnswers, headers, Integer.class);
        try {
            ResponseEntity<Integer> r = new RestTask<Integer>().execute(params).get();

            if (r.getStatusCode().value() == 200) {
                Integer userScore = r.getBody();

            } else {
                JsonObject obj = JsonParser.parseString(r.getBody().toString()).getAsJsonObject();
                if (!obj.isJsonNull())
                    Toast.makeText(getActivity(), String.format("Error: %s \n Message: %s", obj.get("status"), obj.get("msg")), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Exception", e.toString());
        }

        playGame.setEnabled(true);
        // updates user scores
        getUsersScore();
    }

}
