import React, {FC, useState} from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import "./Game.css"
import {Button} from "@material-ui/core";
import {Form} from "react-bootstrap";
import {Question, Quiz} from "../../http/httpTypes";
import { getQuiz} from "../../http/http";

interface IProps extends StateProps, RouteComponentProps<any> {

}

const Game: FC<IProps> = (props) => {

    const [play, setPlay] = useState<boolean>(false);
    const [type, setType] = useState<string>("");
    const [quiz, setQuiz] = useState<Quiz>({id :-1, owner : "", questions : []});
    const [id, setId] = useState<number>(-1)

    const handlePlay = () =>{
        setPlay(true)
    }

    const handleType =(quizType : string) =>{
        setType(quizType);
    }

    const handleQuizId = (event : any) =>{
        if (event.key === 'Enter') {
            getProfessorQuiz();
            event.target.value="";
        }
    }
    const changeId = (event : any) =>{
        setId(event.target.value)
    }
    const getProfessorQuiz =()=>{
        getQuiz(props.token,id, props.idiom.idiom).then(
            response =>{
                setQuiz(response.data)
            }
        )
    }

    return (
    <div className="game-page-wrapper">
        <h3 className="game-page-header" hidden = {type !== ""}>{props.idiom.game.title}</h3>

        <div className="game-wrapper">
            <Button className='play-button' onClick={handlePlay} hidden={play}>{props.idiom.game.play}</Button>

             {play ?
                <span hidden={type !== ""}> <b>{props.idiom.game.type}</b>
                    <p></p>
                    <p><Button className='gameOption-button' onClick ={()=>handleType("professor")}>{props.idiom.game.professor}</Button></p>
                    <p><Button className='gameOption-button' onClick ={()=>handleType("random")}>{props.idiom.game.random}</Button></p>
                    <p><Button className='gameOption-button' onClick={()=>handleType("custom")}>{props.idiom.game.custom}</Button></p>
                </span>
             : null}
            {type === "random"?
                    <>
                        <h3 className="game-page-header">{props.idiom.game.random}</h3>
                    </>
                    :type === "custom"?
                        <>
                            <h3 className="game-page-header">{props.idiom.game.custom}</h3>
                        </>
                    :type === "professor"?
                        <>
                            <h3 className="game-page-header">{props.idiom.game.professor}</h3>
                            <p/>
                            <Form hidden = {quiz.id !== -1}>
                                <Form.Label>{props.idiom.game.insert}</Form.Label><p/>
                                <Form.Control type ="id" style = {{width :"25%"}} onChange ={changeId} onKeyPress = {handleQuizId}></Form.Control>
                            </Form>
                        </>
                :null}

        </div>
    </div>
  );
}

export default connect(stateToProps, feedbackToProps)(Game);

