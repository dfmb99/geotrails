import React, {FC, useState} from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import "./Game.css"
import {Button} from "@material-ui/core";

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
                <> <b>Do You Want to Play a Game?</b>
                 <p>Não implementado</p> </>
             : null}

        </div>
    </div>
  );
}

export default connect(stateToProps, feedbackToProps)(Game);

