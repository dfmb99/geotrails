import {connect} from "react-redux";
import {feedbackToProps, StateProps, stateToProps} from "../../../store/appStore";
import React, {CSSProperties, FC, useCallback, useEffect, useState} from 'react';
import {RouteComponentProps} from "react-router";
import {Group} from "../../../http/httpTypes";
import {delGroupTitle,delGroupQuiz, delGroupPath, getGroup, joinGroup} from "../../../http/http";
import {Button, TextField, Tooltip} from "@material-ui/core";
import GeneralServices from './../../../services/GeneralServices.json';
import './SingleGroup.css'
import {Path, Quiz} from "../../../http/httpTypes";
import {AiOutlineCopy} from "react-icons/ai"
import {FcCheckmark} from "react-icons/fc"
import {BsPencilSquare} from "react-icons/bs"

import {
    MdDelete,
    MdExplore,
    MdSecurity,MdForum

} from "react-icons/md";
import {Dropdown} from "react-bootstrap";
import ButtonGroup from "@material-ui/core/ButtonGroup";
import AddElement from "../AddElement/AddElement";

interface IProps extends StateProps, RouteComponentProps<any> {
}
const yesStyle : CSSProperties = {
    fontWeight: 'bold',
    backgroundColor: '#3e8e41',
    width: '15vw',
    height:'15vh',
    outline: 'none',
    color: 'white',
    marginLeft:'15%',
    fontSize:'x-large'

}

const noStyle : CSSProperties = {
    fontWeight: 'bold',
    backgroundColor: 'red',
    width: '15vw',
    height:'15vh',
    outline: 'none',
    color: 'white',
    marginLeft:'65%',
    fontSize:'x-large',
    marginTop:'-18vh'

}
const SingleGroup: FC<IProps> = (props) => {
    const [PATHS,SETPATHS] = useState<string>(props.idiom.group.paths)
    const [QUIZZES,SETQUIZZES] = useState<string>(props.idiom.group.quizzes)
    const [FORUM,SETFORUM] = useState<string>(props.idiom.group.forum)


    const [joined, setJoined] = useState<boolean>(false);
    const [group,setGroup] = useState<Group>({id:0, name:"", owner :"", users:[], paths:[], quizzes:[], titles:[]})
    const [copied,setCopied] = useState<boolean>(false);
    const [groupPaths, setGroupPaths] = useState<Path[]>([])
    const [groupQuizzes,setGroupQuizzes] = useState<Quiz[]>([])
    const [page, setPage] = useState<number>(0)
    const [elements, setElements] = useState<number>(9)
    const [search, setSearch] = useState<string>('')
    const [get, setGet] = useState<string>(FORUM)
    const [openNewContent, setOpenNewContent] = useState<boolean>(false);
    const [refresh, setRefresh] = useState<boolean>(false);

    useEffect(()=>{
        if(props.token !== '') {
            getGroup(props.token, props.match.params.id, props.idiom).then(
                response => {
                    setGroup(response.data);
                },
                err => {

                }
            )
        }
    },[props.token,refresh])

    useEffect(()=>{
        if(get === PATHS){
            setGet(props.idiom.group.paths)
        }else if(get ===QUIZZES){
            setGet(props.idiom.group.quizzes)
        }else if(get === FORUM){
            setGet(props.idiom.group.forum)
        }
        SETPATHS(props.idiom.group.paths)
        SETQUIZZES(props.idiom.group.quizzes)
        SETFORUM(props.idiom.group.forum)
    },[props.idiom])
    useEffect(()=>{
        if(group.id !== 0 && props.token !== ''){
            for(let i = 0; i < group.users.length; i++){
                if(group.users[i] === props.user){
                    setJoined(true);
                }
            }
        }
    },[group])



    const enterGroup = ()=>{
        if(props.token !== '' && group.id !== 0){
            joinGroup(props.token, group.id, props.user, props.idiom).then(
                response=>{
                    props.setFeedback({type: "success", isOpen: true, message: props.idiom.group.joined+group.name})
                    setGroup({...group, users:[...group.users ,props.user]})
                },
                err=>{

                }
            )
        }
    }
    const handleTextfield = (event: any) => {
        setSearch(event.target.value)
    }
    const handleSearch = () => {
        if (search !== '' && search !== undefined) {
            if (get === PATHS) {

            } else if (get === QUIZZES) {

            }
        }
    }
    const copyInvite = ()=>{
        let text = document.createElement("textarea")
        text.innerText = "https://geotrails.oa.r.appspot.com/group/"+group.id
        document.body.appendChild(text)
        text.select()
        document.execCommand('copy')
        text.remove()
        setCopied(true)
        props.setFeedback({type: "success", isOpen: true, message: props.idiom.groups.linkCopied})

    }
    const removePath = (pathID:number, index: number)=>{
        delGroupPath(props.token, group.id, pathID, props.idiom).then(
            response=>{
                let prev : any = group.paths;
                delete prev[pathID]
                setGroup({...group, paths:prev})
                props.setFeedback({type: "success", isOpen: true, message: props.idiom.group.pathRemoved})
            },
            err=>{

            }
        )
    }
    const removeQuiz =(quizID:number,index: number)=>{
        delGroupQuiz(props.token,group.id, quizID, props.idiom).then(
            response=>{
                let prev : any = group.quizzes
                delete prev[quizID]
                setGroup({...group, paths:prev})
                props.setFeedback({type: "success", isOpen: true, message: props.idiom.group.quizRemoved})
            },
            err=>{

            }
        )
    }
    const removeTitle = (t:string, index: number)=>{
        delGroupTitle(props.token, group.id, t, props.idiom).then(
            response=>{
                setGroup({...group, titles:group.titles.filter((tl,fIndex)=>index!== fIndex)})
                props.setFeedback({type: "success", isOpen: true, message: props.idiom.group.titleRemoved})
            },
            err=>{

            }
        )
    }
    const newContent = ()=>{
        setOpenNewContent(true)

    }
    const newContentCallbackFunction = useCallback(
        (callbackInfo: any) => {
            if (callbackInfo === 'forgot') {
                setOpenNewContent(false)
                props.setFeedback({isOpen: true, type: "warning", message: props.idiom.group.cancelAction})

            }else if(callbackInfo === 'done') {
                setRefresh(!refresh);
                setOpenNewContent(false)
                if (get === PATHS) {
                    props.setFeedback({isOpen: true, type: "success", message: props.idiom.group.pathAdded})
                } else if (get === QUIZZES) {
                    props.setFeedback({isOpen: true, type: "success", message: props.idiom.group.quizAdded})
                } else if (get === FORUM) {
                    props.setFeedback({isOpen: true, type: "success", message: props.idiom.group.titleAdded})
                }
            }else if(callbackInfo === 'invalid'){
                setOpenNewContent(false)
                props.setFeedback({isOpen: true, type: "error", message: props.idiom.group.invalidLink})
            } else
                setOpenNewContent(true)
        }, [])

    return(
        <div className="group-wrapper">
            {!joined && props.token !== '' && group.id !== 0?
              <>
                   <h4 className="invite">{props.idiom.group.invited}"{group.name}". {props.idiom.group.wantJoin}</h4>

                   <Button style={yesStyle} onClick={enterGroup}>{props.idiom.group.accept}</Button>
                   <Button style={noStyle} onClick={()=>props.history.push(GeneralServices.paths.home)}>{props.idiom.group.deny}</Button>

              </>

            : joined && props.token !== '' && group.id !== 0?
                <div>
                    <p className='welcome-wrapper'>{props.idiom.group.welcome}{group.name}</p>
                    <div className='group-input-wrapper'>
                        <TextField onChange={handleTextfield} className='textfield-input-wrapper'
                                   label={props.idiom.paths.search}/>
                        <Button onClick={handleSearch} className='button-input-wrapper'>{props.idiom.paths.doSearch}</Button>
                        {get === PATHS ?
                            <>
                            {props.user === group.owner?
                                    <Button onClick={newContent} className='button-input-wrapper'>{props.idiom.group.addPath}</Button>
                                    :null}
                                    </>
                        : get === QUIZZES ?
                                <>
                                {props.user === group.owner?
                                        <Button onClick={newContent} className='button-input-wrapper'>{props.idiom.group.addQuiz}</Button>
                                :null}
                                </>
                        : get === FORUM ?
                                    <Button onClick={newContent} className='button-input-wrapper'>{props.idiom.group.addTitle}</Button>
                        :null}

                        <Dropdown as={ButtonGroup}>
                            <Dropdown.Toggle id="dropdown-item-button" className='drop-menu-wrapper'>{get}</Dropdown.Toggle>
                            <Dropdown.Menu className='drop-menu-buttons'>
                                <Dropdown.Item as="button" onClick={() => setGet(FORUM)}>{props.idiom.group.forum}</Dropdown.Item>
                                <Dropdown.Item as="button" onClick={() => setGet(PATHS)}>{props.idiom.group.paths}</Dropdown.Item>
                                <Dropdown.Item as="button" onClick={() => setGet(QUIZZES)}>{props.idiom.group.quizzes}</Dropdown.Item>

                            </Dropdown.Menu>
                        </Dropdown>
                        {!copied ?
                            <Tooltip title={props.idiom.group.copyInvite}>
                            <Button onClick = {copyInvite} style={{outline:"none"}}><AiOutlineCopy style={{transform:"scale(3.0)"}}/></Button>
                            </Tooltip>
                            :
                            <Button disabled><FcCheckmark style={{transform:"scale(3.0)"}}></FcCheckmark></Button>
                        }

                    </div>
                    {get === PATHS ?
                        <>
                            {group.paths !== undefined  ?
                                <>

                                    {Object.keys(group.paths).map((id,index)=>(
                                        <div className = "list-elements-wrapper">
                                            <div className="group-title-wrapper">{group.paths[id]}</div>

                                            <Tooltip title={props.idiom.group.pathTooltip}>
                                                <Button className="buttons-wrapper" onClick={()=>props.history.push(GeneralServices.paths.map+"/"+id)}><MdExplore style={{"transform":"scale(3.0)"}}></MdExplore></Button>
                                            </Tooltip>
                                            {group.owner === props.user ?
                                                    <Button className="buttons-wrapper" style={{"marginLeft":"65vw","marginTop":"-7.2vh"}} onClick={()=>removePath(parseInt(id),index)}><MdDelete style={{"transform":"scale(3.0)"}}></MdDelete></Button>

                                                :null

                                            }
                                        </div>
                                    ))}
                                </>

                            :
                                <div>
                                    <h4 className = "no-elements">{props.idiom.group.noPaths}</h4>
                                </div>
                            }
                            </>

                    : get === QUIZZES ?
                            <>
                                {group.quizzes !== undefined  ?
                                    <>
                                        {Object.keys(group.quizzes).map((gq, index)=>(
                                            <div className = "list-elements-wrapper">
                                                <div className="group-title-wrapper">{group.quizzes[gq]}</div>

                                                <Tooltip title={props.idiom.group.quizTooltip}>
                                                    <Button className="buttons-wrapper" onClick={()=>props.history.push(GeneralServices.paths.quizz+"/"+gq)}><BsPencilSquare style={{"transform":"scale(3.0)"}}></BsPencilSquare></Button>
                                                </Tooltip>
                                                {group.owner === props.user ?

                                                        <Button className="buttons-wrapper" style={{"marginLeft":"65vw","marginTop":"-7.2vh"}} onClick={()=>removeQuiz(parseInt(gq), index)}><MdDelete style={{"transform":"scale(3.0)"}}></MdDelete></Button>

                                                    :null

                                                }
                                            </div>
                                        ))}
                                    </>

                                    :
                                    <div>
                                        <h4 className = "no-elements">{props.idiom.group.noQuizzes}</h4>
                                    </div>
                                }
                            </>
                            : get === FORUM ?
                                <>
                                    {group.titles !== undefined && group.titles.length > 0 ?
                                        <>
                                            {group.titles.map((t, index)=>(
                                                <div className = "list-elements-wrapper">
                                                    <div className="group-title-wrapper">{t}</div>

                                                    <Tooltip title={props.idiom.group.forumTooltip}>
                                                        <Button className="buttons-wrapper" onClick={()=>props.history.push(GeneralServices.paths.group+"/"+group.id+"/"+t)}><MdForum style={{"transform":"scale(3.0)"}}></MdForum></Button>
                                                    </Tooltip>
                                                    {group.owner === props.user ?
                                                        <Button className="buttons-wrapper" style={{"marginLeft":"65vw","marginTop":"-7.2vh"}} onClick={()=>removeTitle(t,index)}><MdDelete style={{"transform":"scale(3.0)"}}></MdDelete></Button>

                                                        :null

                                                    }
                                                </div>
                                            ))}
                                        </>

                                        :
                                        <div>
                                            <h4 className = "no-elements">{props.idiom.group.noForums}</h4>
                                        </div>
                                    }
                                </>
                    :null}
                </div>
            :null}
            <AddElement opened={openNewContent} type ={get} callback = {newContentCallbackFunction} groupID ={group.id}></AddElement>
        </div>
    );
}

export default connect(stateToProps, feedbackToProps)(SingleGroup);