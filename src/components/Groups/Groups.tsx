import {connect} from "react-redux";
import {feedbackToProps, StateProps, stateToProps} from "../../store/appStore";
import React, {FC, useCallback, useEffect, useState} from 'react';
import {RouteComponentProps} from "react-router";
import {Group} from "../../http/httpTypes";
import {delGroup, getGroups} from "../../http/http";
import "./Groups.css";
import {Button, TextField, Tooltip} from "@material-ui/core";
import Logotipo from "../../assets/Logotipo.svg"
import GeneralServices from './../../services/GeneralServices.json';

import {
    MdArrowBack, MdArrowForward,
    MdDelete
} from "react-icons/md";
import {GrGroup} from "react-icons/gr"
import AreYouSure from "../../utils/AreYouSure";

interface IProps extends StateProps, RouteComponentProps<any> {
}

const Groups: FC<IProps> = (props) => {
    const [groups, setGroups] = useState<Group[]>([])
    const [elements, setElements] = useState<number>(9)
    const [page, setPage] = useState<number>(0)
    const [search, setSearch] = useState<string>('')
    const [youSure, setYouSure] = useState<boolean>(false)
    const [deleted, setDeleted] = useState<number>(-1)
    const [total, setTotal] = useState<number>(0)

    useEffect(() => {
        if (props.token !== '') {
            getGroups(props.token, 'owner', props.user, 'title', null, page, elements, props.user,props.idiom.idiom).then(
                response => {
                    setGroups(response.data)
                }
            )
        }
    }, [props.token])
    const handleTextfield = (event: any) => {
        setSearch(event.target.value)
    }
    const handleSearch = () => {
        if (search !== '' && search !== undefined)
            getGroups(props.token, 'owner', search, 'title', null, page, elements, props.user,props.idiom.idiom).then(
                response => {
                    setGroups(response.data)
                    setTotal(response.data.total)
                }
            )
    }

    const deleteGroup = ( index:number)=>{
        setYouSure(true);
        setDeleted(index);


    }

    const sureCallbackFunction = useCallback(
        (sure: boolean) => {
            setYouSure(false)
            if (props.token !== '' && sure) {
                console.log(groups)
                console.log(deleted)
                delGroup(props.token, groups[deleted].id, props.idiom.idiom).then(
                    response => {
                        setGroups(groups.filter((p, i) => i !== deleted))
                        setDeleted(-1)
                        props.setFeedback({type: "success", isOpen: true, message: props.idiom.groups.deleted})
                    },
                    err => {
                    }
                )

            }
        }, [props.token,deleted, groups]
    )

    const changePage =(p:number)=>{
        if(p >0){
            setPage(p);
        }
    }

    return(
      <div className = 'groups-wrapper'>
          <p className='welcome-wrapper'>{props.idiom.groups.welcome}</p>
          <div className='groups-input-wrapper'>
              <TextField onChange={handleTextfield} className='textfield-input-wrapper'
                         label={props.idiom.paths.search}/>
              <Button onClick={handleSearch} className='button-input-wrapper'>{props.idiom.paths.doSearch}</Button>
          </div>
          {groups !== undefined && groups.length > 0 ?
              <>
              {groups.map((g,index)=>(
                  <div className="list-groups-wrapper">
                      <div className="group-title-wrapper">{g.name}</div>
                      <div className="owner-wrapper">{props.idiom.groups.owner}{g.owner}</div>

                      <Tooltip title={props.idiom.groups.groupsTooltip}>
                        <Button className="buttons-wrapper" onClick={()=>props.history.push(GeneralServices.paths.group+"/"+g.id)}><GrGroup style={{"transform":"scale(3.0)"}}></GrGroup></Button>
                      </Tooltip>
                      {g.owner === props.user ?
                          <Tooltip title={props.idiom.groups.deleteTooltip}>
                          <Button className="buttons-wrapper" style={{"marginLeft":"65vw","marginTop":"-7.2vh"}} onClick={()=>deleteGroup(index)}><MdDelete style={{"transform":"scale(3.0)"}}></MdDelete></Button>
                          </Tooltip>
                          :null

                      }
                  </div>


                  ))}
                  </>
          :
              <div>
                <h4 className = "no-groups">{props.idiom.groups.noGroups}</h4>
              </div>
          }
          <div className='paging-wrapper'>
              {total > elements ?
                  <>
                      {total <= (page + 1) * elements ?
                          <Button className='page-wrapper' onClick={() => changePage(page - 1)}>
                              <MdArrowBack className='icon-button'/> {props.idiom.path.back} </Button>
                          : null}

                      {total > (page + 1) * elements && page !== 0 ?
                          <>
                              <Button className='page-wrapper' onClick={() => changePage(page - 1)}>
                                  <MdArrowBack className='icon-button'/> {props.idiom.path.back} </Button>
                              <Button className='page-wrapper' onClick={() => changePage(page + 1)}>
                                  {props.idiom.path.more} <MdArrowForward className='icon-button'/></Button>
                          </>
                          : total > (page + 1) * elements && page === 0 ?
                              <>
                                  <Button className='page-wrapper' onClick={() => changePage(page + 1)}>
                                      {props.idiom.path.more} <MdArrowForward className='icon-button'/></Button>
                              </>
                              :
                              null}
                  </>
                  : null}
          </div>
          <AreYouSure open={youSure} message={props.idiom.sure.message} yes={props.idiom.sure.yes}
                      no={props.idiom.sure.no} callback={sureCallbackFunction}/>

      </div>
    );
}

export default connect(stateToProps, feedbackToProps)(Groups);