import React, {FC} from 'react';
import {dispatchToProps, StateProps, stateToProps} from "../../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";

interface IProps extends StateProps, RouteComponentProps<any> {
}

const Sentiment: FC<IProps> = (props) => {



    return (
        <div>
            Sentiment
        </div>
    )
}

export default connect(stateToProps, dispatchToProps)(Sentiment)
  