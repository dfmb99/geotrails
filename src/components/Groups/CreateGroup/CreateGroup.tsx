import React, {CSSProperties, FC, useEffect, useRef, useState} from 'react';
import "./CreateGroup.css"
import {MdAddCircleOutline, TiDelete} from "react-icons/all";
import {Col, Form, Modal} from "react-bootstrap";
import {Button, Checkbox, Chip, TextField, Tooltip} from "@material-ui/core";
import {feedbackToProps, IdiomProps, StateProps, stateToProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {Group} from "../../../http/httpTypes";
import {createGroup} from "../../../http/http";
import {AiOutlineCopy} from "react-icons/ai"
import {FcCheckmark} from "react-icons/fc"



interface IProps extends StateProps, IdiomProps {
    opened: boolean
    callback: any
}


const CreateGroup: FC<IProps> = (props) => {

    const QUESTION = 'question'
    const ANSWER = 'answer'
    const DIFFICULTY = 'difficulty'


    const [valid, setValid] = useState<boolean>(false)
    const [open, setOpen] = useState<boolean>(false)
    const [title, setTitle] = useState<string>("")
    const [invite, setInvite] = useState<string>("")
    const [copied,setCopied] = useState<boolean>(false);


    useEffect(() => {
        setOpen(props.opened);
    }, [props.opened])


    const close = (feedback: string) => {
        setOpen(false)
        props.callback(feedback)
    }



    const errorMessages = () => {
        if(title === ''){
            props.setFeedback({isOpen: true, type: "warning", message: props.idiom.groups.emptyTitle })
        }

    }
    const titleHandler = (event:any) =>{
        const input = event.currentTarget
        const value = input.value
        const id = input.id
        setTitle(value)

    }
    const submitGroup = () =>{
        let g : Group = {id:0,name:title, owner: props.user, users:[props.user],paths:[], quizzes:[]}
        createGroup(props.token, g, props.idiom).then(
            response =>{
                setInvite("https://geotrails.oa.r.appspot.com/groups/"+response.data);
            },
            err =>{

            }
        )
    }

    const handleKeyGroup = (event:any) =>{
        if(event.key === 'Enter'){
            submitGroup()
        }
    }
    const copyInvite = ()=>{
        let text = document.createElement("textarea")
        text.innerText = invite
        document.body.appendChild(text)
        text.select()
        document.execCommand('copy')
        text.remove()
        setCopied(true)

    }



    return (
        <div>
        <Modal  show={open && invite === ''} onHide={() => close("forgot")}
                dialogClassName="add-question-modal">

            <Modal.Header className='add-question-header' style={{"margin":"0 auto"}} >{props.idiom.groups.insertTitle}</Modal.Header>
            <Modal.Body>

                <div className='add-question-wrapper'>

                    <Form.Group className='question-input' >
                        <Form.Control type ="text" 
                                      value={ title !== "" ? title : ''}
                                      onChange={(event:any) => titleHandler(event)} onKeyPress={(event:any)=>handleKeyGroup(event)}/>
                    </Form.Group>
                    <Button className='submit-question-button'
                            onClick={submitGroup} >{props.idiom.groups.submitTitle}</Button>
                </div>


            </Modal.Body>
        </Modal>
            <Modal  show={open && invite !== ''} 
                    dialogClassName="add-question-modal">

                <Modal.Header className='add-question-header' style={{"margin":"0 auto"}}>{props.idiom.groups.inviteLink}</Modal.Header>
                <Modal.Body>

                    <div className='add-question-wrapper'>

                        <Form.Group className='question-input' >
                            <Form.Control style={{"width":"auto","textAlign":"center"}} type ="text" value={invite} aria-readonly={true}/>
                            {!copied ?
                                <Button onClick = {copyInvite}><AiOutlineCopy/></Button>
                                :
                                <Button disabled><FcCheckmark></FcCheckmark></Button>
                            }
                        </Form.Group>

                    </div>


                </Modal.Body>
            </Modal>
        </div>

    );
}

export default connect(stateToProps, feedbackToProps)(CreateGroup);
