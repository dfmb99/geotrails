import React from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";

interface IProps extends StateProps, RouteComponentProps<any> {
}

const Game = () => {
  return (
    <div>
      Game
    </div>
  );
}

export default connect(stateToProps, feedbackToProps)(Game);

