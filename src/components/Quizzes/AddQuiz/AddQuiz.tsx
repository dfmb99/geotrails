import React, {FC, useEffect, useState} from 'react';
import "./AddQuiz.css"
import {feedbackToProps, StateProps, stateToProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {RouteComponentProps} from "react-router";
import {Form} from "react-bootstrap";
import {
    Button,
    Checkbox,
    Divider,
    List,
    ListItem,
    ListItemIcon,
    ListItemText,
    Step,
    StepLabel,
    Stepper
} from "@material-ui/core";
import {Question, Quiz} from "../../../http/httpTypes";
import {createQuiz, getQuestions} from "../../../http/http";

interface IProps extends StateProps, RouteComponentProps<any> {

}

const AddQuiz: FC<IProps> = (props) => {

    const TITLE = 'quizTitle'
    const NUM_QUESTIONS = 'nQuestions'

    const [steps, setStep] = useState<any>([props.idiom.game.chooseType, props.idiom.game.chooseQuestions, props.idiom.game.finish, props.idiom.game.code])
    const [activeStep, setActiveStep] = useState<number>(0)
    const [quiz, setQuiz] = useState<Quiz>({id :0, owner : '' ,name: "", questions : [], gen: "", total:0});
    const [checked, setChecked] = useState<number>(-1)
    const [checkedQuestions, setCheckedQuestions] = useState<any>([])
    const [code, setCode] = useState<number>(0)
    const [questions, setQuestions] = useState<Question[]>([])
    const [page, setPage] = useState<number>(0)
    const [total, setTotal] = useState<number>(0)


    useEffect(() => {
        showQuestions()
    }, [quiz.gen === undefined])
    useEffect(()=>{
        if(props.user!== "")
            setQuiz({...quiz, owner:props.user})
    },[props.user])


    const handleNext = () => {
        if(activeStep === steps.length-2) {
            createQuiz(props.token, quiz , props.idiom.idiom).then(
                response => {
                    setCode(response.data)
                    setQuiz({...quiz, id :0 ,name: "", questions:[], gen: "", total:0})
                    setCheckedQuestions([])
                    setChecked(-1)
                    setQuestions([])
                    setPage(0)
                    setActiveStep((prevActiveStep) => prevActiveStep + 1);
                },
                err =>{
                    props.setFeedback({isOpen: true, type: "error", message: props.idiom.game.error})
                }
            )

        } else if(activeStep === steps.length-1)
            setActiveStep(0)
        else
            setActiveStep((prevActiveStep) => prevActiveStep + 1);
    }


    const handleBack = () => {
        setActiveStep((prevActiveStep) => prevActiveStep - 1);
    }


    const handleChecked = (value: number) =>{
        setChecked(value)
        switch(value){
            case 1:
                setQuiz({...quiz, gen:"random"})
                break
            case 2:
                setQuiz({...quiz, gen:"diff"})
                break
            case 3:
                setQuiz({...quiz, gen: undefined})
                break
        }
    }

    const quizHandler = (event: any) =>{
        const input = event.currentTarget
        const value = input.value
        const id = input.id
        switch(id){
            case TITLE:
                setQuiz({...quiz, name: value as string})
                break
            case NUM_QUESTIONS:
                setQuiz({...quiz, total: value as number})
                break
        }
    }

    const addToQuiz = (id: number) =>{
        let q = checkedQuestions
        if (q.indexOf(id) === -1) {
            q.push(id);
        } else {
            q.splice(q.indexOf(id), 1);
        }
        setCheckedQuestions(q)
        setQuiz({...quiz, questions: q})
    }

    const getColor = (dif: number) =>{
        switch(dif) {
            case 1:
                return {backgroundColor:" rgba(0, 128, 0, 0.2)"}
            case 2:
                return {backgroundColor:" rgba(255, 255, 0, 0.2)"}
            case 3:
                return {backgroundColor:" rgba(255, 165, 0, 0.2)"}
            case 4:
                return {backgroundColor:" rgba(204, 0, 0, 0.2)"}
        }
    }


    const showQuestions= () =>{
        if(props.token !== undefined)
            getQuestions(props.token, page, 10, props.idiom.idiom).then(
                response =>{
                    let q = questions
                    let newQ = response.data.content
                    for(let i = 0; i< newQ.length; i++){
                        q[q.length] = newQ[i]
                    }
                    setQuestions(q)
                    setPage(page+1)
                    setTotal(response.data.total)
                }
            )
    }


    return (
            <div className='create-quiz-wrapper'>
                <h3 className='create-quiz-header'>{props.idiom.game.newQuiz}</h3>
                {activeStep === 0 ?
                    <>
                        <Form.Group className='quiz-title-input' controlId={TITLE}>
                            <Form.Label>{props.idiom.game.quizTitle}</Form.Label><p/>
                            <Form.Control type ="text" placeholder={props.idiom.game.titleEx}
                                          onChange={(event:any) => quizHandler(event)}/>
                        </Form.Group>

                        <List component="nav" className='type-checkbox-wrapper'>
                            <p>{props.idiom.game.type}</p>
                            <Divider/>
                            <ListItem key={1} role={undefined} dense button onClick={() => handleChecked(1)}>
                                <ListItemIcon>
                                    <Checkbox edge="start" checked={checked === 1} tabIndex={-1} disableRipple  color="default"/>
                                </ListItemIcon>
                                <ListItemText  primary={props.idiom.game.createRandom} secondary={props.idiom.game.randomText}/>
                            </ListItem>
                            <ListItem key={2} role={undefined} dense button onClick={() => handleChecked(2)}>
                                <ListItemIcon>
                                    <Checkbox edge="start" checked={checked === 2} tabIndex={-1} disableRipple  color="default"/>
                                </ListItemIcon>
                                <ListItemText  primary={props.idiom.game.createDiff} secondary={props.idiom.game.diffText}/>
                            </ListItem>
                            <ListItem key={3} role={undefined} dense button onClick={() => handleChecked(3)}>
                                <ListItemIcon>
                                    <Checkbox edge="start" checked={checked === 3} tabIndex={-1} disableRipple  color="default"/>
                                </ListItemIcon>
                                <ListItemText  primary={props.idiom.game.createPersonal}  secondary={props.idiom.game.personalText}/>
                            </ListItem>
                        </List>
                    </>
                    : activeStep === 1 ?
                        <> {checked === 3 ?
                            <div >
                                <b>{props.idiom.game.selectQuestion}</b>
                                <List className='question-checkbox-wrapper'  >
                                    {questions.map((q: Question, index: number) => (
                                        <>
                                            <Divider />
                                            <ListItem onClick={() => addToQuiz(q.id)} style={getColor(q.diff)}>
                                                <ListItemIcon>
                                                    <Checkbox edge="start" checked={checkedQuestions.indexOf(q.id) !== -1}
                                                              tabIndex={-1} disableRipple color="default"/>
                                                </ListItemIcon>
                                                <ListItemText primary={q.question}
                                                              secondary={q.answers.map((a: string, i: number) => <>{i+1 +'. '+ a}<br/></>)}/>
                                            </ListItem>
                                            <Divider />

                                        </>
                                    ))}
                                    <Button onClick={showQuestions} hidden={total === questions.length}>{props.idiom.game.more}</Button>
                                </List>
                            </div>
                            :
                            <>
                                <Form.Group className='quiz-number-question-input' controlId={NUM_QUESTIONS}>
                                    <Form.Label>{props.idiom.game.nQuestions}</Form.Label><p/>
                                    <Form.Control type ="number"  min="1"
                                                  onChange={(event:any) => quizHandler(event)}/>
                                </Form.Group>
                            </>
                        }
                        </>
                        : activeStep === 2 ?
                            <b>{props.idiom.game.finishText}</b>
                        : activeStep === 3 ?
                                    <>
                                        <p/>
                                        <h4>{props.idiom.game.showCode}
                                            <a href={"https://geotrails.oa.r.appspot.com/quiz/"+code}>https://geotrails.oa.r.appspot.com/quiz/{code}</a>
                                        </h4>

                                    </>

                        : null}

                <div className='stepper-wrapper'>
                    <Stepper  alternativeLabel activeStep={activeStep} >
                        {steps.map((m:string) => (
                            <Step  color="default"  key={m}>
                                <StepLabel>{m}</StepLabel>
                            </Step>
                        ))}
                    </Stepper>

                    <Button disabled={activeStep === 0 }
                            onClick={handleBack}>{props.idiom.game.back}</Button>
                    <Button
                        variant="contained"
                        onClick={handleNext}
                        disabled={(activeStep === 0 && checked ===-1) || (activeStep === 1 && checked === 3 && checkedQuestions.length === 0)}
                        color="default"
                    >
                        {activeStep === steps.length - 2 ?
                            props.idiom.game.finish
                            : activeStep === steps.length - 1 ?
                                props.idiom.game.newQuiz
                                : props.idiom.game.next}
                    </Button>
                </div>
            </div>

  );
}

export default connect(stateToProps, feedbackToProps)(AddQuiz);
