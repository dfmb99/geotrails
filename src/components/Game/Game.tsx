import React, {FC, useState} from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import "./Game.css"
import {Button} from "@material-ui/core";
import {Form} from "react-bootstrap";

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
                <span hidden={type !== ""}> <b>{props.idiom.game.type}</b>
                    <p></p>
                    <p><Button className='gameOption-button' onClick ={()=>handleType("daily")}>{props.idiom.game.daily}</Button></p>
                    <p><Button className='gameOption-button' onClick={()=>handleType("random")}>{props.idiom.game.random}</Button></p>
                    <p><Button className='gameOption-button' onClick ={()=>handleType("exam")}>{props.idiom.game.exam}</Button></p>
                </span>
             : null}
            {type === "daily" ?
                <>
                     <h3 className="game-page-header">{props.idiom.game.daily}</h3>
                </>
                :type === "random"?
                    <>
                        <h3 className="game-page-header">{props.idiom.game.random}</h3>
                    </>
                    :type === "exam"?
                        <>
                            <h3 className="game-page-header">{props.idiom.game.exam}</h3>
                        </>
                :null}

        </div>
    </div>
  );
}

export default connect(stateToProps, feedbackToProps)(Game);

