import React, {FC, useEffect, useState} from 'react';
import "./AddQuestion.css"
import {MdAddCircleOutline, TiDelete} from "react-icons/all";
import {Col, Form, Modal} from "react-bootstrap";
import {Button, Checkbox} from "@material-ui/core";
import {feedbackToProps, IdiomProps, StateProps, stateToProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {Question} from "../../../http/httpTypes";
import {postQuestion} from "../../../http/http";

interface IProps extends StateProps, IdiomProps {
    opened: boolean
    callback: any
}

const AddQuestion: FC<IProps> = (props) => {

    const QUESTION = 'question'
    const ANSWER = 'answer'
    const DIFFICULTY = 'difficulty'

    const [question, setQuestion] = useState<Question>({ id :0, diff:0, question:"", answers : ['',''], right:-1})
    const [valid, setValid] = useState<boolean>(false)
    const [makeQuestion, setMakeQuestion] = useState<boolean>(false);
    const [open, setOpen] = useState<boolean>(false)

    useEffect(() => {
        setOpen(props.opened);
    }, [props.opened])

    const close = (feedback: string) => {
        setOpen(false)
        props.callback(feedback)
    }

    const addForm = () =>{
        let q = question.answers
        q.push('')
        setQuestion({...question, answers: q})
        console.log(question.answers)
    }

    const deleteForm = (i:number) =>{
        let q = question.answers
        q.splice(i,1)
        setQuestion({...question, answers:q})
        if(question.right === i)
            setQuestion({...question, right:-1})
        console.log(question.answers)
    }


    const answerHandler = (event: any, index: number) =>{
        const input = event.currentTarget
        const value = input.value
        let a = question.answers
        a[index] = value as string
        setQuestion({...question, answers:a})
    }

    const questionHandler = (event:any) =>{
        const input = event.currentTarget
        const value = input.value
        const id = input.id
        switch(id){
            case QUESTION:
                setQuestion({...question, question:value as string})
                break
            case DIFFICULTY:
                setQuestion({...question, diff: value as number})
                break
        }
    }

    const addRight = (index: number) =>{
        setQuestion({...question, right:index})
    }

    useEffect(()=>{
        verifyQuestion()
    },[question])


    const verifyQuestion = () => {
        setValid(true)
        if(question.question === '' || question.right === -1 || question.diff === 0) {
            setValid(false)
        }
        else if(question.question !== '' && question.right !== -1 && question.diff !== 0) {
            for(let i =0; i<question.answers.length; i++){
                if(question.answers[i] === '') {
                    setValid(false)
                }
            }
        }
    }
    const errorMessages = () => {
        if(question.question === '') {
            props.setFeedback({isOpen: true, type: "warning", message: props.idiom.game.warnQuestion })
        }
        else if(question.right === -1) {
            props.setFeedback({isOpen: true, type: "warning", message: props.idiom.game.warnRight })
        }
        else if(question.diff === 0) {
            props.setFeedback({isOpen: true, type: "warning", message: props.idiom.game.warnDif })
        }
        for(let i =0; i<question.answers.length; i++) {
            if (question.answers[i] === '') {
                props.setFeedback({isOpen: true, type: "warning", message: props.idiom.game.warnAnswers})
            }
        }

    }

    const addQuestion = () =>{
        if(!valid)
            errorMessages()
        else if(props.token !== '' ) {
            postQuestion(props.token, question, props.idiom.idiom).then(
                response => {
                    props.setFeedback({isOpen: true, type: "success", message: 'A sua pergunta será validada'})
                    setMakeQuestion(false)
                    setQuestion({id: 0, diff: -1, question: "", answers: ['', ''], right: -1})
                    close("success")
                },
                err => {
                    props.setFeedback({isOpen: true, type: "error", message: 'something went wrong'})
                    close("error")
                }
            )
        }
    }

    return (
        <Modal  show={open} onHide={() => close("forgot")}
               dialogClassName="add-question-modal">

            <Modal.Header className='add-question-header'>{props.idiom.game.addQuestion}</Modal.Header>
            <Modal.Body>

            <div className='add-question-wrapper'>
                <div className='instruction-wrapper' >
                    {props.idiom.game.instruction1}<br/>
                    {props.idiom.game.instruction2} <MdAddCircleOutline className='instruction-icon'/><br/>
                    {props.idiom.game.instruction3}<br/>
                    {props.idiom.game.instruction4}<p/>
                </div>
                <Form.Group className='question-input' controlId={QUESTION}>
                    <Form.Control type ="text" placeholder={props.idiom.game.question}
                                  onChange={(event:any) => questionHandler(event)}/>
                </Form.Group>

                {question.answers.map((a:string|undefined, index:number) =>
                    <>
                        <Form.Group  className='answer-wrapper'>

                                <Checkbox  checked={question.right === index} tabIndex={-1} disableRipple className='checkbox-input'
                                           onClick={() => addRight(index)} color="default"/>


                                <Form.Group key={index} className='answer-input' controlId={ANSWER}>
                                    <Form.Control type ="text" value={ question.answers[index] !== "" ? question.answers[index] : ''}
                                                  onChange={(event:any) => answerHandler(event, index)}>
                                    </Form.Control>
                                </Form.Group>


                                <TiDelete className='delete-icon' onClick={() => deleteForm(index)} />

                        </Form.Group>
                    </>
                )}
                <Button onClick={addForm} style={{marginTop:'-25px'}}  ><MdAddCircleOutline className='add-icon' /></Button>

                <Form.Group as={Form.Row} >
                <Col style={{maxWidth: '50%'}}>
                <Form.Group controlId={DIFFICULTY} style={{"width": "60%"}}  className='diff-wrapper'>
                    <Form.Control as="select" onChange={(event: any) => questionHandler(event)}>
                        <option disabled selected hidden value={0}>{props.idiom.game.diffEmpty}</option>
                        <option value={1}>{props.idiom.game.diffEasy}</option>
                        <option value={2}>{props.idiom.game.diffMedium}</option>
                        <option value={3}>{props.idiom.game.diffHard}</option>
                        <option value={4}>{props.idiom.game.diffVeryHard}</option>
                    </Form.Control>
                </Form.Group>
                </Col>
                <Col style={{maxWidth: '50%'}}>
                         <Button className='submit-question-button' onClick={addQuestion}>{props.idiom.game.submitQuestion}</Button>
                </Col>
                </Form.Group>
            </div>
            </Modal.Body>
        </Modal>
  );
}

export default connect(stateToProps, feedbackToProps)(AddQuestion);
