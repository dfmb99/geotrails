import React, {FC, useCallback, useEffect, useState} from 'react';
import {RouteComponentProps, withRouter} from "react-router";
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
import AutoSnackbar, {AutoSnackbarProps} from "../utils/AutoSnackbar";
import {RegisterForm} from "../../http/httpTypes";
import {PasswordChecker} from "../utils/PasswordChecker";
import {deleteUser, getUser, logoutUser} from "../../http/http";
import {
    Button,
    Dialog, DialogActions,
    DialogContent,
    DialogContentText,
    DialogTitle, List, ListItem,
    TextField
} from "@material-ui/core";
import {MdDelete, MdSave, MdSecurity} from "react-icons/all";
import {connect} from "react-redux";
import {MdAccountBox} from "react-icons/md";
import './Profile.css'


interface IProps extends RouteComponentProps<any>, StoreProps {
}



const Profile: FC<IProps> = (props) => {

    const EMAIL = "email"
    const CITY = "city"
    const DISTRICT = "district"
    const ADDRESS = "address"
    const PHONE = "phone"
    const CELLPHONE = "cellphone"
    const PASSWORD = "password"
    const OLD_PASSWORD = "old_password"
    const PASS_CONFIRM = "confirmation"
    const checker = new PasswordChecker(6)

    const [profile, setProfile] = useState<RegisterForm>({
        username: '',
        name: '',
        email: '',
        password: '',
        phone: '',
        cellPhone: '',
        city:'',
        district:'',
        address: '',
        dateOfBirth: ''
    })

    const [snackbar, setSnackbar] = useState<AutoSnackbarProps>({
        open: false,
        timeout: 3000,
        type: "success",
        message: ''
    })

    const [isTimeout, setIsTimeout] = useState<boolean>(false)
    const [passChange, setPassChange] = useState<boolean>(false)
   // const [newPassword, setNewPassword] = useState<PasswordChanger>({newPwd: '', old: ''})
    const [feedback, setFeedback] = useState({pwd: ' ', confirm: '  '})
    const [deletedInfo, setDeletedInfo] = useState<boolean>(false)

    const snackbarCallbackFunction = useCallback(
        () => {
            setSnackbar({...snackbar, open: false})
        }, [snackbar]
    )

    const retToHome = () => {
        setDeletedInfo(false)
        setIsTimeout(false)
        setPassChange(false)
   //     setNewPassword({newPwd: '', old: ''})
        setFeedback({pwd: ' ', confirm: ' '})
        props.history.push('/')
    }


    useEffect(() => {
        if (props.token !== '')
            getUser(props.token, props.user, props.idiom.idiom).then(
                response => {
                    setProfile(response.data)
                },
                err => {

                }
            )
    }, [props.token, props.user])

    const set = (event: any) => {
        const input = event.currentTarget
        const value = input.value
        const id = input.id
        switch (id) {
            case EMAIL:
                setProfile({...profile, email: value})
                break
            case CITY:
                setProfile({...profile, city: value})
                break
            case DISTRICT:
                setProfile({...profile, district: value})
                break
            case ADDRESS:
                setProfile({...profile, address: value})
                break
            case PHONE:
                setProfile({...profile, phone: value})
                break
            case CELLPHONE:
                setProfile({...profile, cellPhone: value})
                break
        }

    }

    const logout = () => {
        logoutUser(props.token, props.idiom.idiom).then(
            response => {
                console.log(logout)
                localStorage.clear()
                props.logout()
                props.history.push('/')
                setSnackbar({...snackbar, open: true, type: "success", message: "success"})
            },
            err => {
                localStorage.clear()
                props.logout()
                props.history.push('/')
                setSnackbar({...snackbar, open: true, type: "warning", message: "Sessão expirada"})
            }
        )
    }

    const delProfile = () => {
        if (props.token !== '')
            deleteUser(props.token, props.user, props.idiom.idiom).then(
                response => {
                    setSnackbar({...snackbar, open: true, type: "success", message: props.idiom.profile.deleted})
                    setDeletedInfo(true)
                    localStorage.clear()
                    props.logout()
                }
            )
    }


    return (
      <div className='my-profile-wrapper'>

              {

                  profile.username !== "" ?
                      <>
                          <div className='welcome-text'>
                              <MdAccountBox className='profile-icon' />{profile.username}
                          </div>

                          <List>
                              <div className='buttons-wrapper'>
                                      <ListItem button>
                                          <span className='buttons-text'>Update</span>
                                      </ListItem>
                                      <ListItem button onClick={logout}>
                                             <span className='buttons-text'>Logout</span>
                                      </ListItem>
                                      <ListItem button>
                                              <span className='buttons-text'>Delete</span>
                                       </ListItem>
                              </div>
                          </List>
                      </>

                      : <div className='welcome-text'>{props.idiom.profile.login}</div>}

      </div>
  );
}

export default connect(stateToProps, dispatchToProps)(withRouter(Profile));
