import React, {FC, useState} from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import "./Game.css"
import {Button} from "@material-ui/core";

import Stepper from '@material-ui/core/Stepper';
import Step from '@material-ui/core/Step';
import StepLabel from '@material-ui/core/StepLabel';

interface IProps extends StateProps, RouteComponentProps<any> {

}

const Game: FC<IProps> = (props) => {

    const [play, setPlay] = useState<boolean>(false);
    const [makeQuizz, setMakeQuizz] = useState<boolean>(false);
    const [type, setType] = useState<string>("");
    const [steps, setStep] = useState<any>(['Escolher tipo', 'Escolher perguntas', 'Escolher vitimas'])
    const [activeStep, setActiveStep] = useState<number>(0)

    const handlePlay = () =>{
        setPlay(true)
    }

    const handleType =(quizType : string) =>{
        setType(quizType);
    }

    const handleMakeQuizz = () =>{
        setMakeQuizz(true)
    }

    const handleNext = () => {
        if(activeStep === steps.length-1)
            setMakeQuizz(false)
        else
        setActiveStep((prevActiveStep) => prevActiveStep + 1);
    };

    const handleBack = () => {
        setActiveStep((prevActiveStep) => prevActiveStep - 1);
    };



    return (
    <div className="game-page-wrapper">
        <h3 className="game-page-header" hidden = {type !== ""}>{props.idiom.game.title}</h3>

        <div className="game-wrapper">
            <Button className='play-button' onClick={handlePlay} hidden={play}>{props.idiom.game.play}</Button>

             {play ?
                <span hidden={type !== ""}> <b>{props.idiom.game.type}</b>
                    <p></p>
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
                :null}
                <p/>
            {props.role === 2 ?
                <Button className='play-button' onClick={handleMakeQuizz} hidden={play || makeQuizz}>Criar Quiz</Button>
                :
                null}


            {makeQuizz ?
            <>
            {activeStep === 0 ?
             <b>Inserir tipo de quizz</b>
                 : activeStep === 1 ?
                    <b>Inserir Perguntas</b>
                    : activeStep === 2 ?
                        <b></b>
             : null}

            <Stepper alternativeLabel activeStep={activeStep}>
                {steps.map((m:string) => (
                    <Step key={m}>
                        <StepLabel>{m}</StepLabel>
                    </Step>
                ))}
            </Stepper>

            <Button disabled={activeStep === 0} onClick={handleBack} >
                Back
            </Button>
            <Button
                variant="contained"
                color="primary"
                onClick={handleNext}
            >
                {activeStep === steps.length - 1 ? 'Finish' : 'Next'}
            </Button>
            </>

            :null}

        </div>
    </div>
  );
}

export default connect(stateToProps, feedbackToProps)(Game);

