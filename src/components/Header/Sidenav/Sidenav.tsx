import React, {FC, useEffect, useState} from 'react';
import {StateProps, stateToProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {CSSProperties} from '@material-ui/styles';
import {Collapse, Drawer, IconButton, List, ListItem, ListItemIcon, ListItemText} from '@material-ui/core';
import './Sidenav.css'
import {MdMenu, MdAccountCircle, MdExplore, MdSecurity, MdKeyboardArrowRight} from "react-icons/md";
import {FaHome, FaTools, FaGamepad} from 'react-icons/fa'
import {RouteComponentProps} from "react-router";
import GeneralServices from './../../../services/GeneralServices.json'
import {RiAdminLine} from "react-icons/all";
import {ExpandLess, ExpandMore, StarBorder} from "@material-ui/icons";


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

    useEffect(() => {
        setOpen(props.open)
    }, [props.open])

    const close = () => {
        setOpen(false)
        props.callback()
    }

    const goto = (url: string) => {
        props.history.push(url)
        close()
    }


    return (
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
                    <ListItem button onClick={() => goto(GeneralServices.paths.paths)}>
                        <ListItemIcon className='list-item-icon'><MdExplore/></ListItemIcon>
                        <span className='list-item-text'>{props.idiom.sidenav.paths}</span>
                    </ListItem>
                    {props.role < 4 ?
                        <ListItem button onClick={() => goto(GeneralServices.paths.game)}>
                            <ListItemIcon className='list-item-icon'><FaGamepad/></ListItemIcon>
                            <span className='list-item-text'>{props.idiom.sidenav.game}</span>
                        </ListItem>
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
                                    <ListItem button style={{paddingLeft: '2vw'}}>
                                        <ListItemIcon className='list-item-icon'><MdKeyboardArrowRight/></ListItemIcon>
                                        <span className='list-item-text'>{props.idiom.sidenav.reports}</span>
                                    </ListItem>
                                    <ListItem button style={{paddingLeft: '2vw'}}>
                                        <ListItemIcon className='list-item-icon'><MdKeyboardArrowRight/></ListItemIcon>
                                        <span className='list-item-text'>{props.idiom.sidenav.newQuiz}</span>
                                    </ListItem>
                                    <ListItem button style={{paddingLeft: '2vw'}}>
                                        <ListItemIcon className='list-item-icon'><MdKeyboardArrowRight/></ListItemIcon>
                                        <span className='list-item-text'>{props.idiom.sidenav.newQuestion}</span>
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
                </List>
            </div>
        </Drawer>
    );
}

export default connect(stateToProps)(Sidenav);