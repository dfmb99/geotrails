import React, {FC, useCallback, useEffect, useState} from 'react';
import {StateProps, stateToProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {CSSProperties} from '@material-ui/styles';
import {Collapse, Drawer, IconButton, List, ListItem, ListItemIcon} from '@material-ui/core';
import './Sidenav.css'
import {
    MdMenu,
    MdAccountCircle,
    MdExplore,
    MdSecurity,
    MdKeyboardArrowRight,
    MdKeyboardArrowDown
} from "react-icons/md";
import {GrGroup} from "react-icons/gr"
import {FaHome, FaTools, FaGamepad} from 'react-icons/fa'
import {RouteComponentProps} from "react-router";
import GeneralServices from './../../../services/GeneralServices.json'
import AddQuestion from "../../Quizzes/AddQuestion/AddQuestion";
import {GiGraduateCap} from "react-icons/all";
import CreateGroup from "../../Groups/CreateGroup/CreateGroup";
import {FiHelpCircle} from "react-icons/fi"


interface IProps extends StateProps, RouteComponentProps<any> {
    open: boolean
    callback: any
}

const css: CSSProperties = {
    'zIndex': 3000
}

const Sidenav: FC<IProps> = (props) => {

    const [open, setOpen] = useState<boolean>(false)
    const [openCollapse, setOpenCollapse] = useState<boolean>(false)
    const [openNewQuestion, setOpenNewQuestion] = useState<boolean>(false);
    const [openCollapseQuiz, setOpenCollapseQuiz] = useState<boolean>(false)
    const [openCollapseGroup, setOpenCollapseGroup] = useState<boolean>(false)
    const [openNewGroup, setOpenNewGroup] = useState<boolean>(false);
    const [openCollapseTrail, setOpenCollapseTrail] = useState<boolean>(false)

    useEffect(() => {
        setOpen(props.open)
    }, [props.open])

    const close = () => {
        setOpen(false)
        setOpenCollapseTrail(false)
        setOpenCollapseGroup(false)
        setOpenCollapseQuiz(false)
        setOpenCollapse(false)
        props.callback()
    }

    const goto = (url: string) => {
        props.history.push(url)
        close()
    }

    const newQuestion = () => {
        setOpenNewQuestion(true)
        close()
    }
    const newGroup = () =>{
        setOpenNewGroup(true)
        close()
    }

    const newQuestionCallbackFunction = useCallback(
        (callbackInfo: any) => {
            if (callbackInfo === 'forgot') {
                setOpenNewQuestion(false)
                 props.setFeedback({isOpen: true, type: "warning", message: props.idiom.sidenav.questionCancel})
            } else if (callbackInfo === 'success') {
                setOpenNewQuestion(false)
            } else
                setOpenNewQuestion(true)
        }, [])

    const newGroupCallbackFunction = useCallback(
        (callbackInfo: any) => {
            if (callbackInfo === 'forgot') {
                setOpenNewGroup(false)
                props.setFeedback({isOpen: true, type: "warning", message: props.idiom.groups.cancelGroup})
            } else if (callbackInfo === 'success') {
                setOpenNewGroup(false)
            }else if(callbackInfo === 'done'){
                setOpenNewGroup(false)
            } else
                setOpenNewGroup(true)
        }, [])


    return (
        <div>
        <Drawer variant='temporary' anchor='left' open={open} onClose={close} style={css}>
            <div className='sidenav-wrapper'>
                <IconButton className='icon-button-wrapper' color='inherit' onClick={close}><MdMenu/></IconButton>
                <List className='sidenav-list-wrapper'>
                    <ListItem button onClick={() => goto(GeneralServices.paths.home)}>
                        <ListItemIcon className='list-item-icon'><FaHome/></ListItemIcon>
                        <span className='list-item-text'>{props.idiom.sidenav.home}</span>
                    </ListItem>
                    <ListItem button onClick={() => goto(GeneralServices.paths.profile)}>
                        <ListItemIcon className='list-item-icon'><MdAccountCircle/></ListItemIcon>
                        <span className='list-item-text'>{props.idiom.sidenav.profile}</span>
                    </ListItem>

                    <ListItem button onClick={() => setOpenCollapseTrail(!openCollapseTrail)}>
                        <ListItemIcon className='list-item-icon'><MdExplore/></ListItemIcon>
                        <span className='list-item-text'>{props.idiom.sidenav.paths}</span>
                    </ListItem>

                    <Collapse in={openCollapseTrail} timeout="auto" unmountOnExit>
                        <List component="div" disablePadding>
                            <ListItem button style={{paddingLeft: '3vw'}} onClick={() => goto(GeneralServices.paths.paths)}>
                                <ListItemIcon className='list-item-icon'><MdKeyboardArrowRight/></ListItemIcon>
                                <span className='list-item-text'>{props.idiom.sidenav.checkPaths}</span>
                            </ListItem>
                            <ListItem button style={{paddingLeft: '3vw'}} onClick={() => goto(GeneralServices.paths.map)}>
                                <ListItemIcon className='list-item-icon'><MdKeyboardArrowRight/></ListItemIcon>
                                <span className='list-item-text'>{props.idiom.sidenav.createPath}</span>
                            </ListItem>
                            <ListItem button style={{paddingLeft: '3vw'}} onClick={() => goto(GeneralServices.paths.geopoints)}>
                                <ListItemIcon className='list-item-icon'><MdKeyboardArrowRight/></ListItemIcon>
                                <span className='list-item-text'>{props.idiom.sidenav.checkGeopoints}</span>
                            </ListItem>
                            {props.role >= 3 ?
                                <ListItem button style={{paddingLeft: '3vw'}} onClick={() => goto(GeneralServices.paths.geopoint)}>
                                    <ListItemIcon className='list-item-icon'><MdKeyboardArrowRight/></ListItemIcon>
                                    <span className='list-item-text'>{props.idiom.sidenav.createGeopoint}</span>
                                </ListItem>
                            :null}
                        </List>
                    </Collapse>

                    <ListItem button onClick={()=> setOpenCollapseGroup(!openCollapseGroup)}>
                        <ListItemIcon className='list-item-icon' >
                            <span className="dot"><GrGroup style={{"marginBottom":"1.15vh","transform":"scale(0.9)"}}/></span></ListItemIcon>
                        <span className='list-item-text'>{props.idiom.sidenav.groups}</span>
                    </ListItem>
                    <Collapse in={openCollapseGroup} timeout="auto" unmountOnExit>
                        <List component="div" disablePadding>
                            <ListItem button style={{paddingLeft: '3vw'}} onClick ={()=> goto(GeneralServices.paths.groups)}>
                                <ListItemIcon className='list-item-icon'><MdKeyboardArrowRight/></ListItemIcon>
                                <span className='list-item-text'>{props.idiom.sidenav.myGroups}</span>
                            </ListItem>
                            <ListItem button style={{paddingLeft: '3vw'}} onClick ={newGroup}>
                                <ListItemIcon className='list-item-icon'><MdKeyboardArrowRight/></ListItemIcon>
                                <span className='list-item-text'>{props.idiom.sidenav.newGroup}</span>
                            </ListItem>
                        </List>
                    </Collapse>
                    {props.role < 4 ?
                        <>
                        <ListItem button onClick={() => goto(GeneralServices.paths.game)}>
                            <ListItemIcon className='list-item-icon'><FaGamepad/></ListItemIcon>
                            <span className='list-item-text'>{props.idiom.sidenav.game}</span>
                        </ListItem>
                        </>
                        : null
                    }
                    {props.role >= 3 ?
                        <>
                            <ListItem button onClick={() => setOpenCollapse(!openCollapse)}>
                                <ListItemIcon className='list-item-icon'><FaTools/></ListItemIcon>
                                <span className='list-item-text'>{props.idiom.sidenav.backoffice}</span>
                            </ListItem>
                            <Collapse in={openCollapse} timeout="auto" unmountOnExit>
                                <List component="div" disablePadding>
                                    <ListItem button style={{paddingLeft: '3vw'}} onClick={() => goto(GeneralServices.paths.reports)}>
                                        <ListItemIcon className='list-item-icon'><MdKeyboardArrowRight/></ListItemIcon>
                                        <span className='list-item-text'>{props.idiom.sidenav.reports}</span>
                                    </ListItem>
                                    <ListItem button style={{paddingLeft: '3vw'}} onClick={() => setOpenCollapseQuiz(!openCollapseQuiz)}>
                                        <ListItemIcon className='list-item-icon'>
                                            {openCollapseQuiz ?
                                                <MdKeyboardArrowDown/>
                                                :
                                                <MdKeyboardArrowRight/>}
                                        </ListItemIcon>
                                        <span className='list-item-text'>Quizzes</span>
                                    </ListItem>
                                </List>
                            </Collapse>
                            <Collapse in={openCollapseQuiz} timeout="auto" unmountOnExit>
                                <List component="div" disablePadding>
                                    <ListItem button style={{paddingLeft: '6vw'}} onClick={() => goto(GeneralServices.paths.quizzes)}>
                                        <ListItemIcon className='list-item-icon'><MdKeyboardArrowRight/></ListItemIcon>
                                        <span className='quiz-list-item-text'>{props.idiom.sidenav.quizzes}</span>
                                    </ListItem>
                                    <ListItem button style={{paddingLeft: '6vw'}} onClick={() => goto(GeneralServices.paths.quiz)}>
                                        <ListItemIcon className='list-item-icon'><MdKeyboardArrowRight/></ListItemIcon>
                                        <span className='quiz-list-item-text'>{props.idiom.sidenav.newQuiz}</span>
                                    </ListItem>
                                    <ListItem button style={{paddingLeft: '6vw'}} onClick={newQuestion}>
                                        <ListItemIcon className='list-item-icon'><MdKeyboardArrowRight/></ListItemIcon>
                                        <span className='quiz-list-item-text'>{props.idiom.sidenav.newQuestion}</span>
                                    </ListItem>
                                </List>
                            </Collapse>
                        </>
                        : null
                    }
                    {props.role >= 4 ?
                        <ListItem button onClick={() => goto(GeneralServices.paths.admin)}>
                            <ListItemIcon className='list-item-icon'><MdSecurity/></ListItemIcon>
                            <span className='list-item-text'>{props.idiom.sidenav.admin}</span>
                        </ListItem>
                        : null
                    }
                    <ListItem button onClick={() => window.open("https://goncaloac.github.io/geotrails/","_blank")}>
                        <ListItemIcon className='list-item-icon'><FiHelpCircle/></ListItemIcon>
                        <span className='list-item-text'>{props.idiom.sidenav.aboutUs}</span>
                    </ListItem>
                </List>
            </div>
        </Drawer>
            <CreateGroup opened = {openNewGroup} callback={newGroupCallbackFunction}/>
            <AddQuestion opened={openNewQuestion} callback={newQuestionCallbackFunction}/>
        </div>
    );
}

export default connect(stateToProps)(Sidenav);
