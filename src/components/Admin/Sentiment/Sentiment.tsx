import React, {FC, useEffect, useState} from 'react';
import {dispatchToProps, StateProps, stateToProps} from "../../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import {Sentiments} from "../../../http/httpTypes";

interface IProps extends StateProps, RouteComponentProps<any> {
}

const Sentiment: FC<IProps> = (props) => {

    const [sentiments, setSentiment] = useState<Sentiments | undefined>()

    useEffect(() => {
        if(props.token !== '')
            get
    }, [props.token])

    return (
        <div>
            Sentiment
        </div>
    )
}

export default connect(stateToProps, dispatchToProps)(Sentiment)
  