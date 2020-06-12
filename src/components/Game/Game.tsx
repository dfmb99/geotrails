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
import {Question, Quiz} from "../../http/httpTypes";
import { getQuiz} from "../../http/http";

interface IProps extends StateProps, RouteComponentProps<any> {

}

const Game: FC<IProps> = (props) => {

    const [play, setPlay] = useState<boolean>(false);
    const [makeQuiz, setMakeQuiz] = useState<boolean>(false);
    const [type, setType] = useState<string>("");
    const [steps, setStep] = useState<any>(['Escolher tipo', 'Escolher perguntas', 'Aviso/Confirmação'])
    const [activeStep, setActiveStep] = useState<number>(0)
    const [quiz, setQuiz] = useState<Quiz>({id :-1, owner : "",name: "", questions : []});
    const [id, setId] = useState<number>(-1)
    const [checked, setChecked] = useState<number>(-1)

    const handlePlay = () =>{
        setPlay(true)
    }

    const handleType =(quizType : string) =>{
        setType(quizType);
    }

    const handleMakeQuizz = () =>{
        setMakeQuiz(true)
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
            setMakeQuiz(false)
            setActiveStep(0)
        } else if (checked === 3)
            setActiveStep((prevActiveStep) => prevActiveStep + 1);
        else
            setActiveStep(2);
    }

    const handleBack = () => {
        setActiveStep((prevActiveStep) => prevActiveStep - 1);
    }

    const handleChecked = (value: number) =>{
        setChecked(value)
    }

    const quizHandler = (event: any) =>{
        const input = event.currentTarget
        const value = input.value
        const id = input.id
        setQuiz({...quiz, name: value as string})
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
                                <Form.Control type ="id" style = {{width :"25%"}} onChange ={changeId} onKeyPress = {handleQuizId}></Form.Control>
                            </Form>
                        </>
                :null}
                <p/>
            {props.role === 2 ?
                <Button className='play-button' onClick={handleMakeQuizz} hidden={play || makeQuiz}>Criar Quiz</Button>
                :
                null}


            {makeQuiz ?
            <div className='create-quiz-wrapper'>
            {activeStep === 0 ?
                <>
                    <Form className='quiz-title-input'>
                        <Form.Label>Título do Quizz</Form.Label><p/>
                        <Form.Control placeholder='ex. Quiz sobre Rochas Sedimentares' type ="text" onChange={changeId} onKeyPress={handleQuizId}/>
                    </Form>


                    <List component="nav" className='checkbox-wrapper'>
                        <p>Tipo de Quizz</p>
                        <Divider/>
                        <ListItem key={1} role={undefined} dense button onClick={() => handleChecked(1)}>
                            <ListItemIcon>
                                <Checkbox edge="start" checked={checked === 1} tabIndex={-1} disableRipple  color="default"/>
                            </ListItemIcon>
                            <ListItemText  primary='Aleatório único' secondary='Perguntas aleatórias iguais para todos os que realizam os quizes'/>
                        </ListItem>
                        <ListItem key={2} role={undefined} dense button onClick={() => handleChecked(2)}>
                            <ListItemIcon>
                                <Checkbox edge="start" checked={checked === 2} tabIndex={-1} disableRipple  color="default"/>
                            </ListItemIcon>
                            <ListItemText  primary='Aleatório distinto' secondary='Perguntas aleatórias diferentes para todos os que relizam os quizes'/>
                        </ListItem>
                        <ListItem key={3} role={undefined} dense button onClick={() => handleChecked(3)}>
                            <ListItemIcon>
                                <Checkbox edge="start" checked={checked === 3} tabIndex={-1} disableRipple  color="default"/>
                            </ListItemIcon>
                            <ListItemText  primary='Personalizado'  secondary='Pode escolher perguntas por dificuldade ou inserir as suas perguntas'/>
                        </ListItem>
                    </List>
                </>
                 : activeStep === 1 ?
                    <b>Inserir Perguntas</b>
                    : activeStep === 2 ?
                        <b>WARNING</b>
             : null}

            <div className='stepper-wrapper'>
                 <Stepper  alternativeLabel activeStep={activeStep} >
                     {steps.map((m:string) => (
                        <Step  color="default"  key={m}>
                            <StepLabel >{m}</StepLabel>
                        </Step>
                     ))}
                </Stepper>

                <Button disabled={activeStep === 0} onClick={handleBack}>Back</Button>
                 <Button
                    variant="contained"
                    onClick={handleNext}
                    disabled={checked===-1}
                    color="default"
                >
                {activeStep === steps.length - 1 ? 'Finish' : 'Next'}
                </Button>
            </div>
            </div>

            :null}

        </div>
    </div>
  );
}

export default connect(stateToProps, feedbackToProps)(Game);

