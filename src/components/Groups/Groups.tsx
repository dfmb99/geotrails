import {connect} from "react-redux";
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import React, {FC, useCallback, useEffect, useState} from 'react';
import {RouteComponentProps} from "react-router";

interface IProps extends StateProps, RouteComponentProps<any> {
}

const Groups: FC<IProps> = (props) => {
    return(
      <div></div>
    );
}

export default connect(stateToProps, feedbackToProps)(Groups);