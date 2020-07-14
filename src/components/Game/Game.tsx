import React, {FC, useEffect, useState} from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import "./Game.css"
import {Button, Dialog, DialogActions, DialogContent, DialogTitle} from "@material-ui/core";
import {Question} from "../../http/httpTypes";
import {endGame, getGameQuestions, getQuestion} from "../../http/http";
import Confetti from 'react-dom-confetti';
import {IoMdTrophy} from "react-icons/all";
import GeneralServices from "../../services/GeneralServices.json";


interface IProps extends StateProps, RouteComponentProps<any> {
}

const Game: FC<IProps> = (props) => {

    const [play, setPlay] = useState<boolean>(false);
    const [questions, setQuestions] = useState<number[]>([])
    const [openRules, setOpenRules] = useState<boolean>(false);
    const [total, setTotal] = useState<number>(-1);
    const [current, setCurrent] = useState<number>(0);
    const [question, setQuestion] = useState<Question>({ id :-1, diff:-1, question :'', answers : [], right: -1 });
    const [checked, setChecked] = useState<number>(-1);
    const [showAnswer, setShowAnswer] = useState<boolean>(false);
    const [correct, setCorrect] = useState<boolean>(false);
    const [wrong, setWrong] = useState<boolean>( false);
    const [finish, setFinish] = useState<boolean>(false);

    const config = {
        angle: 90,
        spread: 360,
        startVelocity: 30,
        elementCount: 80,
        dragFriction: 0.12,
        duration: 4000,
        stagger: 3,
        width: "10px",
        height: "10px",
        perspective: "500px",
        colors: ["#a864fd", "#29cdff", "#78ff44", "#ff718d", "#fdff6a"]
    };


    const handlePlay = () =>{
        setPlay(true)
    }


    const getQuestions = (n : number) =>{
        if(props.token !== '')
            getGameQuestions(props.token, n, props.idiom.idiom).then(
                response=>{
                    console.log(response.data)
                    setQuestions(response.data)
                    setOpenRules(true)
                    setTotal(n)
                }
            )
    }

    const getNextQuestion =()=>{
        setChecked(-1)
        getQuestion(props.token, questions[current], props.idiom.idiom).then(
            response =>{
                setQuestion(response.data)
                setCurrent(current+1)
                setOpenRules(false)
            }
        )
    }

    const boxColor = (i: number)=>{
        if(showAnswer) {
            if (i === question.right)
                return {backgroundColor: " rgba(0, 128, 0, 1)"}
            else
                return {backgroundColor: " rgba(204, 0, 0, 1)"}
        }
        else if(!showAnswer)
            return {backgroundColor: " rgba(105, 105, 105, 0.2)", color:"black"}
    }

    const verifyAnswer = (a: number) =>{
        if(a === question.right) {
            setCorrect(true)
            setShowAnswer(true)
            if(current === questions.length)
                setFinish(true)
            setTimeout(() => {
                setCorrect(false)
                setShowAnswer(false)
                if(current !== questions.length)
                    getNextQuestion()
            }, 1000);

        }
        if(a !== question.right) {
            setWrong(true)
            setShowAnswer(true)
            setTimeout(() => {
                setWrong(false)
            }, 2000);
        }
    }

    const finishGame = () =>{
        setPlay(false)
        setQuestions([])
        setTotal(-1)
        setCurrent(0)
        setQuestion({ id :-1, diff:-1, question :'', answers : [], right: -1 })
        setChecked(-1)
        setCorrect(false)
        setWrong(false)
        setShowAnswer(false)
        setOpenRules(false)
    }


    useEffect(() => {
        if(finish)
            endGame(props.token,props.user, total, props.idiom.idiom).then(
                response=>{
                    finishGame()
                    setTimeout(() => {
                        setFinish(false)
                    }, 5000);
                    props.setFeedback({isOpen: true, type: "success", message: props.idiom.game.win})
                },
                err=>{
                    finishGame()
                    setTimeout(() => {
                        setFinish(false)
                    }, 5000);
                }
            )
    }, [finish])

    const goto = (url: string) => {
        props.history.push(url)
    }

    return (
    <div className="game-page-wrapper">
        <h1 className="game-page-header">{props.idiom.game.title}</h1>

        <div style={{marginLeft:"50vw"}} >
            <Confetti active={ finish } config={ config }/>
        </div>

        <div className="game-wrapper">
            <Button className='play-button' onClick={handlePlay} hidden={play}>{props.idiom.game.play}</Button><p/>
            <Button className='play-button' onClick={()=>goto(GeneralServices.paths.leaderboard)} hidden={play}><IoMdTrophy/> Leaderboard <IoMdTrophy/></Button>


             {play && questions.length === 0 ?
                <span style={{fontSize : "large"}}>
                    <p></p>
                    <p><Button disabled  className='level-button' style={{width: '40%', backgroundColor:"dimgrey"}} onClick={()=>getQuestions(25)}>{props.idiom.game.level4}</Button></p>
                    <p><Button className='level-button' style={{width: '35%'}} onClick ={()=>getQuestions(15)}>{props.idiom.game.level3}</Button></p>
                    <p><Button className='level-button' style={{width: '30%'}} onClick ={()=>getQuestions(10)}>{props.idiom.game.level2}</Button></p>
                    <p><Button className='level-button' style={{width: '25%'}} onClick ={()=>getQuestions(5)}>{props.idiom.game.level1}</Button></p>
                </span>
             : null}

            <Dialog open={openRules}  keepMounted onClose={() => setOpenRules(false)}>
                <DialogTitle>{props.idiom.game.rulesTitle}</DialogTitle>
                <DialogContent className='rules-content-wrapper'>
                    <span>{props.idiom.game.rules1}<p/>
                        {props.idiom.game.have} {total} {props.idiom.game.rules2}<br/>
                        {props.idiom.game.rules3}<br/>
                        {props.idiom.game.rules4}</span>
                </DialogContent>
                <DialogActions>
                    <Button className='rules-button' variant="outlined" color='primary'
                            onClick={finishGame}>{props.idiom.game.rulesCancel}</Button>
                    <Button variant="contained"
                            onClick={getNextQuestion}>{props.idiom.game.rulesStart}</Button>
                </DialogActions>
            </Dialog>

            {play && questions.length !==0 ?
                <>
                <div className='game-question-wrapper'>
                <b className='question-wrapper'>{question.question}</b>
                    <div className='answer-wrapper'>
                    {question.answers.map((a:string, i:number) =>(
                       <div>
                        <p/>
                           <Button disabled={showAnswer} style={boxColor(i)}
                                   className='answer-button' onClick={() => verifyAnswer(i)} >{a}</Button>
                       </div>
                    ))}
                    </div>
                    <Button className='exit-button' variant="outlined" hidden={!showAnswer || correct}
                            onClick={finishGame}>{props.idiom.game.exit}</Button>
                </div>

                <Dialog open={correct}  keepMounted onClose={() => setCorrect(false)}>
                    <DialogTitle style={{ color:"#3e8e41"}} >{props.idiom.game.right}</DialogTitle>

                </Dialog>

                    <Dialog  open={wrong}  keepMounted onClose={() => setWrong(false)}>
                        <DialogTitle style={{ color:"red"}} >{props.idiom.game.wrong}</DialogTitle>
                    </Dialog>

                    <Dialog  open={finish}  keepMounted onClose={() => setFinish(false)}>
                        <DialogTitle style={{ color:"black"}} >{props.idiom.game.win1} {total} {props.idiom.game.win2}</DialogTitle>
                    </Dialog>

                </>

            : null}

        </div>
    </div>
  );
}

export default connect(stateToProps, feedbackToProps)(Game);

