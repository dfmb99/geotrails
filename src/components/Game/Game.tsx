import React, {FC} from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import "./Game.css"
import {Button} from "@material-ui/core";

interface IProps extends StateProps, RouteComponentProps<any> {

}

const Game: FC<IProps> = (props) => {

    return (
    <div className="game-page-wrapper">
        <h3 className="game-page-header">{props.idiom.game.title}</h3>

        <Button className='play-button'>{props.idiom.game.play}</Button>

    </div>
  );
}

export default connect(stateToProps, feedbackToProps)(Game);

