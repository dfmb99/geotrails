import React, {FC, useEffect, useState} from 'react';
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import {RouteComponentProps} from "react-router";
import {connect} from "react-redux";
import "./Game.css"
import {Button, Divider, TextField} from "@material-ui/core";
import {Stepper,
    Step,
    StepLabel,
    List,
    ListItem,
    ListItemText,
    Checkbox,
    ListItemIcon}
    from '@material-ui/core';
import {Form, Col} from "react-bootstrap";

import {Answer, Path, Question, Quiz, Result} from "../../http/httpTypes";
import {createQuiz, getQuestion, getQuestions, getQuestionsById, getQuiz, postQuestion} from "../../http/http";
import {MdAddCircleOutline, TiDelete} from "react-icons/all";
import {setFeedback} from "../../store/feedback/actions";

interface IProps extends StateProps, RouteComponentProps<any> {

}

const Game: FC<IProps> = (props) => {

    const TITLE = 'quizTitle'
    const NUM_QUESTIONS = 'nQuestions'
    const QUESTION = 'question'
    const ANSWER = 'answer'
    const DIFFICULTY = 'difficulty'

    const [play, setPlay] = useState<boolean>(false);
    const [makeQuiz, setMakeQuiz] = useState<boolean>(false);
    const [makeQuestion, setMakeQuestion] = useState<boolean>(false);
    const [type, setType] = useState<string>("");
    const [steps, setStep] = useState<any>(['Escolher tipo', 'Escolher perguntas', 'Terminar'])
    const [activeStep, setActiveStep] = useState<number>(0)
    const [quiz, setQuiz] = useState<Quiz>({id :0, owner : '' ,name: "", questions : [], gen: "", total:0});
    const [id, setId] = useState<number>(-1)
    const [checked, setChecked] = useState<number>(-1)
    const [questions, setQuestions] = useState<Question[]>([])
    const [page, setPage] = useState<number>(0)
    const [checkedQuestions, setCheckedQuestions] = useState<any>([])
    const [code, setCode] = useState<number>(0)
    const [total, setTotal] = useState<number>(0)
    const [question, setQuestion] = useState<Question>({ id :0, diff:0, question:"", answers : ['',''], right:-1})
    const [valid, setValid] = useState<boolean>(false)
    const [answer,setAnswer] = useState<Answer>({id : 0, quizz : 0, owner :props.user, result:[]})
    const [evaluation, setEval] = useState<number>(-200);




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

        }
    }

    const changeId = (event : any) =>{
        setId(event.target.value)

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

    const getProfessorQuiz =()=>{
        getQuiz(props.token,id, props.idiom.idiom).then(
            response =>{
                setQuiz(response.data)
                setAnswer({...answer, quizz : id})

            },
            err=>{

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
    const submitAnswers = () =>{
        let correctAns = 0;
        let score = 0;
        for(let i = 0; i < questions.length; i++){
            if(answer.result[i] !== undefined && answer.result[i].expected === answer.result[i].given){
                correctAns++;
            }else if(answer.result[i] !== undefined && answer.result[i].given !== undefined && answer.result[i].expected !== answer.result[i].given){
                correctAns -= 0.5;
            }
        }
        score = (correctAns/questions.length)*100
        setEval(score);

    }


    const handleAddQuestion = () =>{
        setMakeQuestion(true)
    }


    const addForm = () =>{
        let q = question.answers
        q.push('')
        setQuestion({...question, answers: q})
    }

    const deleteForm = (i:number) =>{
        let q = question.answers
        q.splice(i,1)
        setQuestion({...question, answers:q})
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
            props.setFeedback({isOpen: true, type: "warning", message: 'preencha a pergunta'})
        }
        else if(question.right === -1) {
            props.setFeedback({isOpen: true, type: "warning", message: 'insira a resposta correta'})
        }
        else if(question.diff === 0) {
            props.setFeedback({isOpen: true, type: "warning", message: 'insira dificuldade'})
        }
        else {
            for(let i =0; i<question.answers.length; i++){
                if(question.answers[i] === '') {
                    props.setFeedback({isOpen: true, type: "warning", message: 'preencha todas as respostas'})
                }
            }
        }
    }

    const addQuestion = () =>{
        console.log(props.token)
        console.log(question)
        if(!valid)
            errorMessages()
        else if(props.token !== '' )
            postQuestion(props.token, question, props.idiom.idiom).then(
                 response=>{
                    props.setFeedback({isOpen: true, type: "success", message: 'A sua pergunta será validada'})
                    setMakeQuestion(false)
                    setQuestion({ id :0, diff:-1, question:"", answers : ['',''], right:-1})
                 },
                 err => {
                    props.setFeedback({isOpen: true, type: "error", message: 'something went wrong'})
                 }
             )
    }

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
        console.log(answer.result)
    }


    return (
    <div className="game-page-wrapper">
        <h3 className="game-page-header" hidden = {type !== ""}>{props.idiom.game.title}</h3>

        <div className="game-wrapper">
            <Button className='play-button' onClick={handlePlay} hidden={play || makeQuiz || makeQuestion}>{props.idiom.game.play}</Button>

             {play ?
                <span style={{fontSize : "large"}} hidden={type !== ""}> <b>{props.idiom.game.type}</b>
                    <p></p>
                    <p><Button className='play-button' onClick ={()=>handleType("professor")}>{props.idiom.game.professor}</Button></p>
                    <p><Button className='play-button' disabled onClick ={()=>handleType("random")}>{props.idiom.game.random}</Button></p>
                    <p><Button className='play-button' disabled onClick={()=>handleType("custom")}>{props.idiom.game.custom}</Button></p>
                </span>
             : null}
            {type === "random" ?
                    <>
                        <h3 className="game-page-header">{props.idiom.game.random}</h3>
                    </>
                    :type === "custom"?
                        <>
                            <h3 className="game-page-header">{props.idiom.game.custom}</h3>
                        </>
                    :type === "professor" && evaluation === -200?
                        <>
                            <h3 className="game-page-header">{props.idiom.game.professor}</h3>
                            <p/>

                            <p className='game-insert-code' hidden ={quiz.id !== 0}>{props.idiom.game.insert}</p>
                            <TextField hidden = {quiz.id !== 0} onChange = {changeId} onKeyPress = {handleQuizId}/>
                        </>

                :null}

                <p/>
            {props.role >1 ?
                <>
                <Button className='play-button' onClick={handleAddQuestion} hidden={play || makeQuiz || makeQuestion}>{props.idiom.game.newQuestion}</Button><p/>
                <Button className='play-button' onClick={handleMakeQuizz} hidden={play || makeQuiz || makeQuestion}>{props.idiom.game.newQuiz}</Button>
                </>
                :
                null}

            {makeQuestion ?
                <div className='add-question-wrapper'>
                    <div className='instruction-wrapper' >
                    <h5>{props.idiom.game.addQuestion} </h5>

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
                        <Form.Group as={Form.Row} >
                        <Col style={{maxWidth: '5%'}}>
                            <Checkbox  checked={question.right === index} tabIndex={-1} disableRipple
                                       onClick={() => addRight(index)} color="default"/>
                        </Col>
                            <Col style={{maxWidth: '90%'}}>

                                 <Form.Group key={index} className='question-input' controlId={ANSWER}>
                                      <Form.Control type ="text" placeholder={index+1 +'.'}
                                                    onChange={(event:any) => answerHandler(event, index)}>
                                      </Form.Control>

                                 </Form.Group>
                            </Col>
                            <Col style={{maxWidth: '5%', marginRight:'2%'}}>
                                <Button  onClick={() => deleteForm(index)}><TiDelete className='delete-icon'/></Button>
                            </Col>
                        </Form.Group>
                        </>
                    )}
                    <Button onClick={addForm} style={{marginTop:'-25px'}}  ><MdAddCircleOutline className='add-icon' /></Button>

                    <Form.Group controlId={DIFFICULTY} style={{"width": "20%"}} >
                        <Form.Label >{props.idiom.path.difficulty}</Form.Label>
                        <Form.Control as="select" onChange={(event: any) => questionHandler(event)}>
                            <option disabled selected hidden value={0}>{props.idiom.path.diffEmpty}</option>
                            <option value={1}>{props.idiom.game.diffEasy}</option>
                            <option value={2}>{props.idiom.game.diffMedium}</option>
                            <option value={3}>{props.idiom.game.diffHard}</option>
                            <option value={4}>{props.idiom.game.diffVeryHard}</option>
                        </Form.Control>
                    </Form.Group>

                    <p/><Button className='submit-question-button' onClick={addQuestion}>{props.idiom.game.submitQuestion}</Button>
                </div>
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

                <Button disabled={activeStep === 0 }
                        onClick={handleBack}>{props.idiom.game.back}</Button>
                 <Button
                    variant="contained"
                    onClick={handleNext}
                    disabled={checked===-1 || (activeStep === 1 && checked === 3 && checkedQuestions.length === 0)}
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

        <div style={{marginTop: "6vh"}}hidden ={type === "" || evaluation !== -200}>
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
                        <input type="radio" name={"answer_"+q.question} id = {"option_"+String.fromCharCode(97 + index2)} value ={String.fromCharCode(97 + index2)}
                        onClick={() =>makeAnswered(index1,index2)} checked ={answer.result[index1] !== undefined && answer.result[index1].given === index2}/>
                        <span style={{fontWeight : "bold"}}>  {String.fromCharCode(97 + index2)}. </span>
                        <span>{a}</span>
                    </div>

                ))}
                <p/>
            </>
        ))}

        {questions.length > 0 ?
            <Button hidden = {quiz.id === 0 || evaluation !== -200} className="submit-answers-buttons-wrapper" onClick = {submitAnswers}> {props.idiom.game.submit}</Button>
        :null}
        </div>
        <div hidden = {evaluation === -200}>
            <h3 style={{textAlign : "center", marginTop:"30vh"}}>A sua pontuação neste quiz foi de {evaluation}%</h3>
        </div>
    </div>

  );
}

export default connect(stateToProps, feedbackToProps)(Game);

