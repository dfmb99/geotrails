import React, {FC, useEffect, useState} from 'react';
import {StateProps, stateToProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {CSSProperties} from '@material-ui/styles';
import {Drawer, IconButton, List, ListItem, ListItemIcon} from '@material-ui/core';
import './Sidenav.css'
import {MdMenu, MdContacts} from "react-icons/md";
import {FaHome, FaTools} from 'react-icons/fa'
import AccountCircleIcon from '@material-ui/icons/AccountCircle';
import ExploreIcon from '@material-ui/icons/Explore';
import {RouteComponentProps} from "react-router";



interface IProps extends StateProps, RouteComponentProps<any> {
    open: boolean
    callback: any
}

const css: CSSProperties = {
    'zIndex': 3000
}

const Sidenav: FC<IProps> = (props) => {

    const [open, setOpen] = useState<boolean>(false)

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
            <div className='button-wrapper'>
                <IconButton className='icon-button-wrapper' color='inherit'  onClick={close}>
<MdMenu/>
                </IconButton>
                <div className='menu-wrapper'>
                    <List>
                        <div className='menu-navlink'>
                            <ListItem button onClick={() => goto('/')}>
                                <ListItemIcon className='menu-link-icon'><FaHome/></ListItemIcon>
                                <span className='menu-link-text'>{props.idiom.sidenav.home}</span>
                            </ListItem>
                        </div><p/>
                        <div className='menu-navlink'>
                            <ListItem button onClick={() => goto('/')}>
                                <ListItemIcon className='menu-link-icon'><AccountCircleIcon/></ListItemIcon>
                                <span className='menu-link-text'>{props.idiom.sidenav.profile}</span>
                            </ListItem>
                        </div><p/>
                        <div className='menu-navlink'>
                            <ListItem button onClick={() => goto('/')}>
                                <ListItemIcon className='menu-link-icon'><ExploreIcon/></ListItemIcon>
                                <span className='menu-link-text'>{props.idiom.sidenav.paths}</span>
                            </ListItem>
                        </div><p/>
                            <div className='menu-navlink'>
                                <ListItem button onClick={() => goto('/backoffice')}>
                                    <ListItemIcon className='menu-link-icon'><FaTools/></ListItemIcon>
                                    <span className='menu-link-text'>{props.idiom.sidenav.backoffice}</span>
                                </ListItem>
                            </div>

                    </List>
                </div>
            </div>
        </Drawer>
    );
}

export default connect(stateToProps)(Sidenav);
