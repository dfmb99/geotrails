import React, {CSSProperties, FC, useEffect, useRef, useState} from 'react';
import "./AddPathQuiz.css"
import {MdAddCircleOutline, TiDelete} from "react-icons/all";
import {Col, Form, Modal} from "react-bootstrap";
import {Button, Checkbox, Chip, Tooltip} from "@material-ui/core";
import {feedbackToProps, IdiomProps, StateProps, stateToProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {Path, Question, Quiz} from "../../../http/httpTypes";
import {createQuiz, postAllQuestions, postQuestion} from "../../../http/http";

const ChipStyle: CSSProperties = {
    margin: '1.2vh 0.5vh',
    backgroundColor: 'white',
    border: 'solid',
    borderWidth: '1px',
    color: '#3e8e41'
}

interface IProps extends StateProps, IdiomProps {
    opened: boolean
    callback: any
    clickedPath : Path
}


const AddPathQuiz: FC<IProps> = (props) => {

    const QUESTION = 'question'
    const ANSWER = 'answer'
    const DIFFICULTY = 'difficulty'

    let ansRef : any = useRef();
    let questRef:any =useRef();

    const [question, setQuestion] = useState<Question>({ id :0, diff:5, question:"", answers : ['',''], right:-1})
    const [valid, setValid] = useState<boolean>(false)
    const [makeQuestion, setMakeQuestion] = useState<boolean>(false);
    const [open, setOpen] = useState<boolean>(false)
    const [questions, setQuestions] = useState<Question[]>([])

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
    const deleteQuestion =(index:number)=>{

        setQuestions(questions.filter((q,i)=> i !==index));
    }


    const addQuestion = () =>{
        if(!valid)
            errorMessages()
        else if(props.token !== '' ) {
            setQuestions([...questions, question])
            setQuestion({id: 0, diff: 5, question: "", answers: ['', ''], right: -1})
            ansRef = '';
            questRef = '';

        }
    }
    const submitQuiz =()=>{

      if(props.token !== '' ) {
                postAllQuestions(props.token, questions, props.idiom.idiom).then(
                    response => {
                            let pathQuiz : Quiz = {id : 0, owner: props.user,name: props.clickedPath.title + " Quizz", questions: response.data,
                                path: props.clickedPath.id};
                            createQuiz(props.token, pathQuiz, props.idiom.idiom).then(
                                response =>{
                                    setQuestions([])
                                    setMakeQuestion(false)
                                    setQuestion({id: 0, diff: -1, question: "", answers: ['', ''], right: -1})
                                    close("success")
                                },
                                err=>{
                                    props.setFeedback({isOpen: true, type: "error", message: 'Ocorreu um erro inesperado'})
                                    close("error")
                                }
                            )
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
                    {props.idiom.game.instruction5}<br/>
                    {props.idiom.game.instruction4}<p/>
                    {props.idiom.game.instruction6}<p/>
                </div>
                <Form.Group className='question-input' controlId={QUESTION}>
                    <Form.Control type ="text" placeholder={props.idiom.game.question}
                                  value={ question.question !== "" ? question.question : ''}
                                  onChange={(event:any) => questionHandler(event)} ref={questRef}/>
                </Form.Group>

                {question.answers.map((a:string|undefined, index:number) =>
                    <>
                        <Form.Group  className='answer-wrapper'>

                                <Checkbox  checked={question.right === index} tabIndex={-1} disableRipple className='checkbox-input'
                                           onClick={() => addRight(index)} color="default"/>


                                <Form.Group key={index} className='answer-input' controlId={ANSWER}>
                                    <Form.Control type ="text" value={ question.answers[index] !== "" ? question.answers[index] : ''}
                                                  onChange={(event:any) => answerHandler(event, index)} ref ={ansRef}>
                                    </Form.Control>
                                </Form.Group>


                                <TiDelete className='delete-icon' onClick={() => deleteForm(index)} />

                        </Form.Group>
                    </>
                )}
                <Button onClick={addForm} style={{marginTop:'-25px'}}  ><MdAddCircleOutline className='add-icon' /></Button>
                <div>
                    {questions.map((q, index) => (
                        <Chip onDelete={() => deleteQuestion(index)} style={ChipStyle} label={"Pergunta " +Number(index+1)}/>
                    ))}
                </div>

                <Form.Group as={Form.Row} >
                <Col style={{maxWidth: '50%'}}>
                    <Button className='submit-question-button' onClick={addQuestion}>{props.idiom.game.addQ}</Button>
                </Col>
                <Col style={{maxWidth: '50%'}}>
                    {questions.length < 3 ?
                        <Tooltip title="Mínimo de 3 perguntas">
                        <span>
                         <Button className='submit-question-button' disabled={questions.length < 3}
                                 onClick={submitQuiz}>{props.idiom.game.submitQ}</Button>
                        </span>
                        </Tooltip>
                        :
                        <Button className='submit-question-button' disabled={questions.length < 3}
                                onClick={submitQuiz}>{props.idiom.game.submitQ}</Button>
                    }
                </Col>
                </Form.Group>
            </div>
            </Modal.Body>
        </Modal>
  );
}

export default connect(stateToProps, feedbackToProps)(AddPathQuiz);
