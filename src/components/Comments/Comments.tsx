import React, {FC, useEffect, useRef, useState} from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import {connect} from "react-redux";
import './Comments.css'
import {Message} from "../../http/httpTypes";
import {Avatar, TextField} from "@material-ui/core";
import {IoMdSend} from "react-icons/all";
import {addComment, getComments} from "../../http/http";

interface IProps extends StateProps {
    path: number
    callback:any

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

    const [messages, setMessages] = useState<Message[]>([])
    const [text,setText] = useState<string>("");
    const reference = useRef<any>(null);

    useEffect(() => {
        props.callback(messages)
    }, [messages])

    useEffect(()=>{
        if(reference.current !== null)
            reference.current.scrollIntoView({ behavior: "smooth" });
    },[])
    useEffect(()=>{

        if(props.token !== '' && props.path !== undefined) {
            console.log(props.profilePic)
            getComments(props.token, "path", props.path.toString(), "instant", 0, 25, props.idiom.idiom).then(
                response => {

                    setMessages(response.data.content)
                }
            )
        }
    },[props.token])

    const submitComment = () =>{

        if(text !== '') {

            addComment(props.token,props.idiom.idiom,{id : 0, path : props.path, text: text,owner:props.user,
                instant : "", profilePic:props.profilePic}).then(
                response=>{
                    setMessages([...messages,response.data])
                    reference.current.scrollIntoView({ behavior: "smooth" });
                },
                err=>{

                }
            )
            setText("")
        }
    }
    const handleComment = (event : any) =>{
        if (event.key === 'Enter') {
            submitComment();
            event.target.value="";
        }
    }
    const changeMessage = (event : any) =>{
        setText(event.target.value)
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
                                <div className='comment-wrapper' ref={index === messages.length-1? reference : null}>
                                    <div className='header-flex-wrapper'>
                                        <Avatar className='avatar-wrapper' src={m.profilePic}/>
                                        <div>
                                            <span className='username-style'>{m.owner}</span>
                                            <span className='instant-style'>{new Date(parseInt(m.instant)).toLocaleString()}</span>
                                        </div>
                                    </div>
                                    <span className='comment-text-wrapper'>{m.text}</span>
                                </div>
                                <footer>Página: {(index/25 +1).toFixed(0)}/{(messages.length/25 +1).toFixed(0)}</footer>

                            </>
                        ))
                    }
                    </>
                : null}

            </div>
            <div className='add-comment-wrapper'>
                <Avatar className='my-avatar-wrapper' src={props.profilePic}></Avatar>
                <TextField multiline rows={4} fullWidth className='add-comment-text' onChange = {changeMessage} onKeyPress = {handleComment}/>
                <IoMdSend className='add-comment-button' onClick = {submitComment} />
            </div>
        </div>
    )
}

export default connect(stateToProps, feedbackToProps)(Comments);
  