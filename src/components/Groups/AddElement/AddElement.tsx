import React, {FC, useEffect, useState} from 'react';
import {Form, Modal} from "react-bootstrap";
import {Button} from "@material-ui/core";
import {feedbackToProps, IdiomProps, StateProps, stateToProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {addGroupPath, addGroupQuiz, addGroupTitle} from "../../../http/http";

interface IProps extends StateProps, IdiomProps {
    opened: boolean
    callback: any
    type : string
    groupID: number
}

const AddElement: FC<IProps> = (props) => {
    const PATHS = props.idiom.group.paths
    const QUIZZES = props.idiom.group.quizzes
    const FORUM = props.idiom.group.forum

    const [open, setOpen] = useState<boolean>(false)
    const [content, setContent] = useState<string>("")
    const [currentType, setCurrentType] = useState<string>(FORUM)
    const [gID, setGID]=useState<number>(0)

    useEffect(() => {
        setOpen(props.opened);
    }, [props.opened])
    useEffect(()=>{
        setCurrentType(props.type)
    },[props.type])
    useEffect(()=>{
        setGID(props.groupID)
    },[props.groupID])


    const submitContent=()=>{

        if(props.type === PATHS){
            let pathVec : string[] = content.split('/');
            if(pathVec[pathVec.length-2] !== "map"){
                props.callback('invalid')
            }else
            addGroupPath(props.token,gID , parseInt(pathVec[pathVec.length-1]), props.idiom).then(
                response=>{
                    close("done")
                    setContent("")
                }
            )

        }else if(props.type === QUIZZES){
            let quizVec : string[] = content.split('/');
            if(quizVec[quizVec.length-2] !== "quiz"){
                props.callback('invalid')
            }else
            addGroupQuiz(props.token, gID, parseInt(quizVec[quizVec.length-1]), props.idiom).then(
                response=>{
                    close("done")
                    setContent("")
                }
            )
        }else if(props.type === FORUM){
            addGroupTitle(props.token, gID, content, props.idiom).then(
                response=>{
                    close("done")
                    setContent("")
                }
            )
        }
    }

    const contentHandler = (event:any) =>{
        const input = event.currentTarget
        const value = input.value
        const id = input.id
        setContent(value)

    }
    const close = (feedback: string) => {
        setOpen(false)
        props.callback(feedback)
    }
    const handleKeyGroup = (event:any) =>{
        if(event.key === 'Enter'){
            submitContent()
        }
    }
  return (
      <div>
      <Modal style ={{"marginTop":"17.5vh"}} show={open } onHide={() => close("forgot")}
             dialogClassName="add-question-modal">
          {currentType === FORUM ?
          <Modal.Header className='add-question-header' style={{"margin":"0 auto"}} >{props.idiom.group.insertTitle}</Modal.Header>
              : currentType === PATHS ?
                  <Modal.Header className='add-question-header' style={{"margin":"0 auto"}} >{props.idiom.group.insertPath}</Modal.Header>
                  :currentType === QUIZZES ?
                      <Modal.Header className='add-question-header' style={{"margin":"0 auto"}} >{props.idiom.group.insertQuiz}</Modal.Header>
                      : null}
          <Modal.Body>

              <div className='add-question-wrapper'>

                  <Form.Group className='question-input' >
                      <Form.Control type ="text"
                                    value={ content!== "" ? content : ''}
                                    onChange={(event:any) => contentHandler(event)} onKeyPress={(event:any)=>handleKeyGroup(event)}/>
                  </Form.Group>
                  <Button className='submit-question-button'
                          onClick={()=>submitContent()} >{props.idiom.groups.submitTitle}</Button>
              </div>


          </Modal.Body>
      </Modal>
      </div>
  );
}

export default connect(stateToProps, feedbackToProps)(AddElement)
  