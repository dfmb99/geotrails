import React, {FC, useEffect, useState} from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import "./Quizz.css"
import {Button, TextField} from "@material-ui/core";
import {Answer, Question, Quiz, QuizResult, Result} from "../../http/httpTypes";
import {getQuestion, getQuestions, getQuestionsById, getQuiz, postResult} from "../../http/http";

interface IProps extends StateProps, RouteComponentProps<any> {

}

const Quizz: FC<IProps> = (props) => {


    const [play, setPlay] = useState<boolean>(false);
    const [type, setType] = useState<string>("");
    const [quiz, setQuiz] = useState<Quiz>({id :0, owner : '' ,name: "", questions : [], gen: "", total:0});
    const [id, setId] = useState<number>(-1)
    const [questions, setQuestions] = useState<Question[]>([])
    const [page, setPage] = useState<number>(0)
    const [total, setTotal] = useState<number>(0)
    const [answer,setAnswer] = useState<Answer>({id : 0, quizz : 0, owner:props.user, result:[]})
    const [evaluation, setEval] = useState<number>(-200);
    const [result, setResult] = useState<QuizResult>({ access: [], id: 0, owner: '', questions: [], quizz: 0, results: []})

    const handlePlay = () =>{
        setPlay(true)
    }

    const handleType =(quizType : string) =>{
        setType(quizType);
    }


    const changeId = (event : any) =>{
        setId(event.target.value)

    }

    const submitResult = () => {

        if(result.quizz !== 0)
            postResult(props.token,result, props.idiom.idiom).then(
                response=>{
                },
                err =>{
                }
            )
    }

    useEffect(()=>{
        if(props.token !== '') {
            getQuiz(props.token, props.match.params.id, props.idiom.idiom).then(
                response => {
                    setQuiz(response.data)
                    let allQ : Question[] = []
                    for(let i = 0; i < response.data.questions.length; i++){
                        getQuestion(props.token,response.data.questions[i], props.idiom.idiom).then(
                            response=>{
                                allQ[i] = response.data
                            },
                            err=>{

                            }
                        )
                    }
                    setQuestions(allQ)
                    console.log(allQ)
                    setAnswer({...answer, quizz: props.match.params.id})
                },
                err => {
                }
            )
        }

    },[props.token])
    useEffect(()=>{
        setQuestions(questions)
        console.log(questions)
    },[questions])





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


    const submitAnswers = () =>{
        let correctAns = 0;
        let score = 0;
        let q = []
        let r = []
        for(let i = 0; i < questions.length; i++){

            if(answer.result[i] !== undefined && answer.result[i].expected === answer.result[i].given){
                correctAns++;
            } else if(answer.result[i] !== undefined && answer.result[i].given !== undefined && answer.result[i].expected !== answer.result[i].given){
                if(correctAns > 0) correctAns -= 0.5;
            }
            q[i]=questions[i].id
            r[i]=answer.result[i]
            //setResult({...result, questions:[...result.questions, answer.id], result:[...result.result, answer.result[i]] })
        }

        score = (correctAns/questions.length)*100
        setEval(score);
        setResult({...result, access: [props.user, quiz.owner], questions: q, id: 0, owner: props.user, quizz: quiz.id, results:r})
    }

    useEffect(()=> {
        if (quiz.id !== 0) {
            getQuestionsById(props.token,quiz.questions, props.idiom.idiom).then(
                response=>{
                    setQuestions(response.data);

                }
            )
        }
    },[quiz])


    const makeAnswered = (questionNum: number,optionChosen: number) => {
        let re: Result = {given: optionChosen, expected: questions[questionNum].right}
        if (answer.result[questionNum] !== undefined && re.given === answer.result[questionNum].given) {
            answer.result[questionNum].given = undefined;
            setAnswer({...answer, result: answer.result})
        } else {

            let aux: Result[] = answer.result;
            aux[questionNum] = re
            setAnswer({...answer, result: aux})
        }

    }


    return (
        <div className="game-page-wrapper">
            <h3 className="game-page-header" style = {{marginTop: "10vh"}} hidden = {type !== ""}>{quiz.name}</h3>
            <div hidden = {evaluation === -200}>
                <h3 style={{textAlign : "center", marginTop:"15vh"}}>{props.idiom.game.evaluation}{Math.round(evaluation*10)/10}%</h3>

            </div>


            <div style={{marginTop: "10vh"}} >
                {questions.map((q,index1)=>(

                    <>
                        <div className="questions-wrapper">
                            <p/>
                            <span style={{fontWeight : "bold"}}>{index1+1}. </span>
                            <span>{q.question}</span>
                        </div>
                        {q.answers.map((a:string,index2:number)=>(

                            <div className = "answers-wrapper">
                                <p/>
                                <input type="radio" disabled = {evaluation !== -200} name={"answer_"+q.question} id = {"option_"+String.fromCharCode(97 + index2)} value ={String.fromCharCode(97 + index2)}
                                       onClick={() =>makeAnswered(index1,index2)} checked ={answer.result[index1] !== undefined && answer.result[index1].given === index2}
                                />
                                <span style={{fontWeight : "bold"}}>  {String.fromCharCode(97 + index2)}. </span>
                                {evaluation !== -200 ?
                                    <>
                                    {answer.result[index1] !== undefined && answer.result[index1].given === index2 && answer.result[index1].given !== answer.result[index1].expected ?
                                        <div className = "options-wrapper" style ={{"backgroundColor" :"#F08080"}}>
                                            <span>{a}</span>
                                        </div>
                                        : questions[index1].right === index2 ?
                                            <div className = "options-wrapper" style ={{"backgroundColor" :"lightGreen"}}>
                                                <span>{a}</span>
                                            </div>

                                    : <span>{a}</span>}
                                        </>
                                    :
                                    <span>{a}</span>
                                }
                            </div>

                        ))}
                        <p/>
                    </>
                ))}

                {questions.length > 0 ?
                    <Button hidden = {quiz.id === 0 || evaluation !== -200}
                            className="submit-answers-buttons-wrapper"
                            onClick = {submitAnswers}> {props.idiom.game.submit}</Button>
                    :null}
                    <div hidden = {evaluation === -200}>
                        <Button className="submit-answers-buttons-wrapper"
                            onClick={submitResult} >{props.idiom.game.submit} Resultados</Button>
                    </div>
            </div>

        </div>
    );
}

export default connect(stateToProps, feedbackToProps)(Quizz);

