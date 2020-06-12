import React, {FC, useState} from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import "./Game.css"
import {Button, Divider} from "@material-ui/core";
import {Stepper,
    Step,
    StepLabel,
    List,
    ListItem,
    ListItemText,
    Checkbox,
    ListItemIcon}
    from '@material-ui/core';
import {Form} from "react-bootstrap";
import {Path, Question, Quiz} from "../../http/httpTypes";
import {createQuiz, getQuestions, getQuiz} from "../../http/http";

interface IProps extends StateProps, RouteComponentProps<any> {

}

const Game: FC<IProps> = (props) => {

    const TITLE = 'quizTitle'
    const NUM_QUESTIONS = 'nQuestions'

    const [play, setPlay] = useState<boolean>(false);
    const [makeQuiz, setMakeQuiz] = useState<boolean>(false);
    const [type, setType] = useState<string>("");
    const [steps, setStep] = useState<any>(['Escolher tipo', 'Escolher perguntas', 'Terminar'])
    const [activeStep, setActiveStep] = useState<number>(0)
    const [quiz, setQuiz] = useState<Quiz>({id :0, owner : '' ,name: "", questions : [], gen: "", total:0});
    const [id, setId] = useState<number>(-1)
    const [checked, setChecked] = useState<number>(-1)
    const [questions, setQuestions] = useState<any>([])
    const [page, setPage] = useState<number>(0)
    const [checkedQuestions, setCheckedQuestions] = useState<any>([])
    const [code, setCode] = useState<number>(0)
    const [total, setTotal] = useState<number>(0)

    const handlePlay = () =>{
        setPlay(true)
    }

    const handleType =(quizType : string) =>{
        setType(quizType);
    }

    const handleMakeQuizz = () =>{
        setMakeQuiz(true)
        setQuiz({...quiz, owner: props.user})
        showQuestions()

    }

    const handleQuizId = (event : any) =>{
        if (event.key === 'Enter') {
            getProfessorQuiz();
            event.target.value="";
        }
    }

    const changeId = (event : any) =>{
        setId(event.target.value)
    }

    const getProfessorQuiz =()=>{
        getQuiz(props.token,id, props.idiom.idiom).then(
            response =>{
                setQuiz(response.data)
            }
        )
    }

    const handleNext = () => {
        if(activeStep === steps.length-1) {
            createQuiz(props.token, quiz , props.idiom.idiom).then(
                response => {
                    setCode(response.data)
                    setQuiz({id :0, owner : '' ,name: "", questions:[], gen: "", total:0})
                    setMakeQuiz(false)
                    setActiveStep(0)
                    setCheckedQuestions([])
                    setChecked(-1)
                    setQuestions([])
                    setPage(0)
                }
            )
        } else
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
        console.log(value)
        switch(id){
            case TITLE:
                setQuiz({...quiz, name: value as string})
                break
            case NUM_QUESTIONS:
                setQuiz({...quiz, total: value as number})
                break
        }
    }


    const showQuestions= () =>{
        if(props.token !== undefined)
        getQuestions(props.token, page, 10, props.idiom.idiom).then(
            response =>{
                console.log(response.data)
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

    const addToQuiz = (id: number) =>{
        let q = checkedQuestions

        if (q.indexOf(id) === -1) {
            q.push(id);
        } else {
            q.splice(q.indexOf(id), 1);
        }

        setCheckedQuestions(q)
        setQuiz({...quiz, questions: q})
        console.log(quiz)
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

    return (
    <div className="game-page-wrapper">
        <h3 className="game-page-header" hidden = {type !== ""}>{props.idiom.game.title}</h3>

        <div className="game-wrapper">
            <Button className='play-button' onClick={handlePlay} hidden={play || makeQuiz}>{props.idiom.game.play}</Button>

             {play ?
                <span hidden={type !== ""}> <b>{props.idiom.game.type}</b>
                    <p></p>
                    <p><Button className='gameOption-button' onClick ={()=>handleType("professor")}>{props.idiom.game.professor}</Button></p>
                    <p><Button className='gameOption-button' onClick ={()=>handleType("random")}>{props.idiom.game.random}</Button></p>
                    <p><Button className='gameOption-button' onClick={()=>handleType("custom")}>{props.idiom.game.custom}</Button></p>
                </span>
             : null}
            {type === "random"?
                    <>
                        <h3 className="game-page-header">{props.idiom.game.random}</h3>
                    </>
                    :type === "custom"?
                        <>
                            <h3 className="game-page-header">{props.idiom.game.custom}</h3>
                        </>
                    :type === "professor"?
                        <>
                            <h3 className="game-page-header">{props.idiom.game.professor}</h3>
                            <p/>
                            <Form hidden = {quiz.id !== -1}>
                                <Form.Label>{props.idiom.game.insert}</Form.Label><p/>
                                <Form.Control type ="id" style = {{width :"25%"}} onChange ={changeId} onKeyPress = {handleQuizId}/>
                            </Form>
                        </>
                :null}
                <p/>
            {props.role >1 ?
                <Button className='play-button' onClick={handleMakeQuizz} hidden={play || makeQuiz}>{props.idiom.game.new}</Button>
                :
                null}


            {makeQuiz ?
            <div className='create-quiz-wrapper'>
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
             : null}

            <div className='stepper-wrapper'>
                 <Stepper  alternativeLabel activeStep={activeStep} >
                     {steps.map((m:string) => (
                        <Step  color="default"  key={m}>
                            <StepLabel >{m}</StepLabel>
                        </Step>
                     ))}
                </Stepper>

                <Button disabled={activeStep === 0} onClick={handleBack}>{props.idiom.game.back}</Button>
                 <Button
                    variant="contained"
                    onClick={handleNext}
                    disabled={checked===-1}
                    color="default"
                >
                {activeStep === steps.length - 1 ? props.idiom.game.finish : props.idiom.game.next}
                </Button>
            </div>
            </div>

            :null}

            {code !== 0 ?
            <>
            <p/>
            <h4>{props.idiom.game.code}{code}</h4>
            </>
            : null}

        </div>
    </div>
  );
}

export default connect(stateToProps, feedbackToProps)(Game);

