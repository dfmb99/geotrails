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

    const handlePlay = () =>{
        setPlay(true)
    }

    return (
    <div className="game-page-wrapper">
        <h3 className="game-page-header">{props.idiom.game.title}</h3>

        <div className="game-wrapper">
            <Button className='play-button' onClick={handlePlay} hidden={play}>{props.idiom.game.play}</Button>

             {play ?
                <> <b>Escolhe o tipo de jogo</b>
                    <p></p>
                    <p><Button className='gameOption-button'>{props.idiom.game.daily}</Button></p>
                    <p><Button className='gameOption-button'>{props.idiom.game.random}</Button></p>
                    <p><Button className='gameOption-button'>{props.idiom.game.exam}</Button></p>
                </>
             : null}

        </div>
    </div>
  );
}

export default connect(stateToProps, feedbackToProps)(Game);

