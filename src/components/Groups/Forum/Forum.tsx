import React, {FC, useCallback, useEffect, useState} from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import {Message} from "../../../http/httpTypes";
import {getGroupMessages} from "../../../http/http";
import Comments from "../../Comments/Comments";
import "./Forum.css"

interface IProps extends StateProps, RouteComponentProps<any> {

}
const Forum: FC<IProps> = (props) => {
    const [comments, setComments] = useState<Message[]>([])


    const title = props.match.params.title;


    const callbackComments = useCallback(
        (callbackInfo: Message[]) => {
            setComments(callbackInfo);
        }, [comments])


  return (
    <div className="forum-wrapper">
        <h3 className="welcome-wrapper">{title}</h3>
            <Comments title={title} {...props} group= {props.match.params.id} callback={callbackComments}/>
    </div>
  );
}

export default connect(stateToProps, feedbackToProps)(Forum);
  