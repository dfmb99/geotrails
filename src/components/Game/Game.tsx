import React, {FC, useEffect, useState} from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import "./Game.css"
import {Button, TextField} from "@material-ui/core";
import {Answer, Question, Quiz, QuizResult, Result} from "../../http/httpTypes";
import {getQuestions, getQuestionsById, getQuiz, postResult} from "../../http/http";

interface IProps extends StateProps, RouteComponentProps<any> {

}

const Game: FC<IProps> = (props) => {

    const [play, setPlay] = useState<boolean>(false);
    const [type, setType] = useState<string>("");

    const handlePlay = () =>{
        setPlay(true)
    }

    const handleType =(quizType : string) =>{
        setType(quizType);
    }

    return (
    <div className="game-page-wrapper">
        <h3 className="game-page-header" hidden = {type !== ""}>{props.idiom.game.title}</h3>

        <div className="game-wrapper">
            <Button className='play-button' onClick={handlePlay} hidden={play}>{props.idiom.game.play}</Button>

             {play ?
                <span style={{fontSize : "large"}} hidden={type !== ""}> <b>{props.idiom.game.type}</b>
                    <p></p>
                    <p><Button className='play-button' onClick ={()=>handleType("professor")}>{props.idiom.game.professor}</Button></p>
                    <p><Button className='play-button'  onClick ={()=>handleType("random")}>{props.idiom.game.random}</Button></p>
                    <p><Button className='play-button'  onClick={()=>handleType("custom")}>{props.idiom.game.custom}</Button></p>
                </span>
             : null}

        </div>
    </div>
  );
}

export default connect(stateToProps, feedbackToProps)(Game);

