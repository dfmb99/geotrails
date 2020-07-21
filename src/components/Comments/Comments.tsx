import React, {FC, useEffect, useRef, useState} from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import {connect} from "react-redux";
import './Comments.css'
import {Message} from "../../http/httpTypes";
import {Avatar, Button, TextField, Tooltip} from "@material-ui/core";
import {IoMdSend} from "react-icons/all";
import ReportIcon from '@material-ui/icons/Report';
import {addComment, addTitleComment, getComments, getGroupMessages} from "../../http/http";
import {RouteComponentProps} from "react-router";

interface IProps extends RouteComponentProps<any>, StateProps {
    path?: number
    callback: any
    title?:string
    group ?: number


}

const Comments: FC<IProps> = (props: IProps) => {

    const [messages, setMessages] = useState<Message[]>([])
    const [text, setText] = useState<string>("");
    const [page, setPage]= useState<number>(0);
    const [elements, setElements] = useState<number>(9)
    const reference = useRef<any>(null);
    const [total,setTotal] = useState<number>(0)

    useEffect(() => {
        props.callback(messages)
    }, [messages])

    useEffect(() => {
        if (reference.current !== null)
            reference.current.scrollIntoView({behavior: "smooth"});
    }, [])
    useEffect(() => {

        if (props.token !== '') {
            if(props.path !== undefined) {
                getComments(props.token, "path", props.path.toString(), "instant", page, elements, props.idiom.idiom).then(
                    response => {

                        setMessages(messages.concat(response.data.content));
                        setTotal(response.data.total)
                    }
                )
            }else if(props.group !== undefined && props.title !== undefined){
                getGroupMessages(props.token, props.group, props.title, "instant", page ,elements, props.idiom).then(
                    response =>{
                        setMessages(messages.concat(response.data.content));
                        setTotal(response.data.total);
                    }
                )
            }
        }
    }, [props.token,page])

    const submitComment = () => {

        if (text !== '') {
            if(props.path !== undefined) {
                addComment(props.token, props.idiom.idiom, {
                    id: 0, path: props.path, text: text, owner: props.user,
                    instant: "", profilePic: props.profilePic
                }).then(
                    response => {
                        setMessages([...messages, response.data])
                        reference.current.scrollIntoView({behavior: "smooth"});
                    },
                    err => {

                    }
                )
            }else if (props.title !== undefined && props.group !== undefined){
                addTitleComment(props.token, {
                    id: 0, group:props.group, title:props.title, text: text, owner: props.user,
                    instant: "", profilePic: props.profilePic},props.idiom).then(
                        response =>{
                            setMessages([...messages, response.data])
                            reference.current.scrollIntoView({behavior: "smooth"});
                        }
                )
            }
            setText("")
        }
    }
    const handleComment = (event: any) => {
        if (event.key === 'Enter') {
            submitComment();
            event.target.value = "";
        }
    }
    const changeMessage = (event: any) => {
        setText(event.target.value)
    }
    const getMoreComments = ()=>{
        setPage(page+1)
    }


    return (
        <div>
            <header>Comentários</header>
            <div className='comments-wrapper'>
                {messages !== undefined ?
                    <>
                        {
                            messages.map((m, index) => (
                                <>
                                    <div className='comment-wrapper'
                                         ref={index === messages.length - 1 ? reference : null}>
                                        <div className='header-flex-wrapper'>
                                            <Avatar className='avatar-wrapper' src={m.profilePic}/>
                                            <div>
                                                <span className='username-style'>{m.owner}</span>
                                                <span
                                                    className='instant-style'>{new Date(parseInt(m.instant)).toLocaleString()}</span>
                                            </div>
                                            <div onClick={() => props.history.push('/report')} className='report-button-wrapper'>
                                                <Tooltip title='Reportar abuso'>
                                                    <ReportIcon/>
                                                </Tooltip>
                                            </div>
                                        </div>
                                        <span className='comment-text-wrapper'>{m.text}</span>
                                    </div>


                                </>
                            ))
                        }
                    </>
                    : null}
                    <>
                        {messages.length < total ?
                        <Button onClick={getMoreComments}>Ver Mais</Button>
                            :null}
                </>
            </div>
            <div className='add-comment-wrapper'>
                <Avatar className='my-avatar-wrapper' src={props.profilePic}></Avatar>
                <TextField multiline rows={4} fullWidth className='add-comment-text' onChange={changeMessage}
                           onKeyPress={handleComment}/>
                <IoMdSend className='add-comment-button' onClick={submitComment}/>
            </div>
        </div>
    )
}

export default connect(stateToProps, feedbackToProps)(Comments);
  