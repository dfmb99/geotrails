import React, {FC, useEffect, useRef, useState} from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import {connect} from "react-redux";
import './Comments.css'
import {Message} from "../../http/httpTypes";
import {Avatar, TextField} from "@material-ui/core";
import {IoMdSend} from "react-icons/all";

interface IProps extends StateProps {
    path: number
}

const msgs: Message[] = [
    {id: 1, instant: new Date().toDateString(), owner: "Gonçalo Condeço", path: 158, text: "ola", profilePic: ''},
    {id: 1, instant: new Date().toDateString(), owner: "José Oliveira", path: 158, text: "adeus", profilePic: ''},
    {id: 1, instant: new Date().toDateString(), owner: "Gonçalo Condeço", path: 158, text: "oi", profilePic: ''},
    {id: 1, instant: new Date().toDateString(), owner: "José Oliveira", path: 158, text: "cya", profilePic: ''},
    {id: 1, instant: new Date().toDateString(), owner: "Gonçalo Condeço", path: 158, text: "cucu", profilePic: ''},
    {id: 1, instant: new Date().toDateString(), owner: "José Oliveira", path: 158, text: "fy", profilePic: ''},
    {id: 1, instant: new Date().toDateString(), owner: "Gonçalo Condeço", path: 158, text: "aaaaaa", profilePic: ''},
    {id: 1, instant: new Date().toDateString(), owner: "José Oliveira", path: 158, text: "nope", profilePic: ''},
    {
        id: 1,
        instant: new Date().toDateString(),
        owner: "Gonçalo Condeço",
        path: 158,
        text: "no imagination",
        profilePic: ''
    },
    {id: 1, instant: new Date().toDateString(), owner: "José Oliveira", path: 158, text: "ty", profilePic: ''}
]

const Comments: FC<IProps> = (props: IProps) => {

    const [messages, setMessages] = useState<Message[]>(msgs)

    return (
        <div>
            <div className='comments-wrapper'>
                {messages.map((m, index) => (
                    <>
                        {m.owner === props.user ?
                            <div className='comment-wrapper'>
                                <div className='header-flex-wrapper'>
                                    <Avatar className='avatar-wrapper' src={require('./goncalo.jpg')}/>
                                    <div>
                                        <span className='username-style'>{m.owner}</span>
                                        <span className='instant-style'>{m.instant}</span>
                                    </div>
                                </div>
                                <span className='comment-text-wrapper'>{m.text}</span>
                            </div>
                            :
                            <div className='comment-wrapper'>
                                <div className='header-flex-wrapper'>
                                    <Avatar className='avatar-wrapper' src={require('./ze.jpg')}/>
                                    <div>
                                        <span className='username-style'>{m.owner}</span>
                                        <span className='instant-style'>{m.instant}</span>
                                    </div>
                                </div>
                                <span className='comment-text-wrapper'>{m.text}</span>
                            </div>
                        }
                    </>
                ))}
            </div>
            <div className='add-comment-wrapper'>
                <Avatar className='my-avatar-wrapper' src={require('./ze.jpg')}></Avatar>
                <TextField multiline rows={4} fullWidth className='add-comment-text'/>
                <IoMdSend className='add-comment-button'/>
            </div>
        </div>
    )
}

export default connect(stateToProps, feedbackToProps)(Comments);
  